package com.innbank.innbank_api.controller;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.innbank.innbank_api.dto.ErrorDto;

import feign.FeignException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@RestControllerAdvice
public class ManejadorDeErrores {

   
    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorDto saldo(IllegalStateException e, HttpServletRequest request) {
        log.warn("Rechazada: {}", e.getMessage());
        return crear(HttpStatus.CONFLICT, e.getMessage(), request);
    }

  
    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorDto noExiste(NoSuchElementException e, HttpServletRequest request) {
        log.warn("Rechazada: {}", e.getMessage());
        return crear(HttpStatus.NOT_FOUND, e.getMessage(), request);
    }

    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorDto validacion(MethodArgumentNotValidException e, HttpServletRequest request) {
        String mensaje = e.getBindingResult().getFieldErrors().stream()
            .map(campo -> campo.getField() + ": " + campo.getDefaultMessage())
            .collect(Collectors.joining("; "));
        log.warn("Rechazada: {}", mensaje);
        return crear(HttpStatus.BAD_REQUEST, mensaje, request);
    }

    
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorDto datosInvalidos(IllegalArgumentException e, HttpServletRequest request) {
        log.warn("Rechazada: {}", e.getMessage());
        return crear(HttpStatus.BAD_REQUEST, e.getMessage(), request);
    }

    
    @ExceptionHandler({MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorDto peticionMalFormada(Exception e, HttpServletRequest request) {
        log.warn("Rechazada: {}", e.getMessage());
        return crear(HttpStatus.BAD_REQUEST, "La peticion tiene parametros o JSON invalidos", request);
    }

    @ExceptionHandler(FeignException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ErrorDto servicioExterno(FeignException e, HttpServletRequest request) {
        log.error("Fallo el servicio de tipo de cambio: status {}", e.status());
        return crear(HttpStatus.SERVICE_UNAVAILABLE, "El servicio de tipo de cambio no esta disponible", request);
    }

    private ErrorDto crear(HttpStatus status, String mensaje, HttpServletRequest request) {
        return new ErrorDto(LocalDateTime.now(), status.value(), status.getReasonPhrase(),
                mensaje, request.getRequestURI());
    }
}