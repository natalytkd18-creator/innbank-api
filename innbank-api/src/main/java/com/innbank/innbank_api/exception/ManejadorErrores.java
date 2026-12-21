package com.innbank.innbank_api.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;


import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@RestControllerAdvice
public class ManejadorErrores {


    @ExceptionHandler(SaldoInsuficienteException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> saldo(SaldoInsuficienteException e, HttpServletRequest request) {
        log.warn("Rechazada: {}", e.getMessage());
        return crear(HttpStatus.CONFLICT, e.getMessage(), request);
    }


    @ExceptionHandler(RecursoNoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Object> noExiste(RecursoNoEncontradoException e, HttpServletRequest request) {
        log.warn("Rechazada: {}", e.getMessage());
        return crear(HttpStatus.NOT_FOUND, e.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> validacion(MethodArgumentNotValidException e, HttpServletRequest request) {
        String mensaje = e.getBindingResult().getFieldErrors().stream()
            .map(campo -> campo.getField() + ": " + campo.getDefaultMessage())
            .collect(Collectors.joining("; "));
        log.warn("Rechazada por validacion: {}", mensaje);
        return crear(HttpStatus.BAD_REQUEST, mensaje, request);
    }


    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> datosInvalidos(IllegalArgumentException e, HttpServletRequest request) {
        log.warn("Rechazada: {}", e.getMessage());
        return crear(HttpStatus.BAD_REQUEST, e.getMessage(), request);
    }


    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> faltaParametro(MissingServletRequestParameterException e, HttpServletRequest request) {
        String mensaje = "Falta el parametro '" + e.getParameterName() + "'";
        log.warn("Rechazada: {}", mensaje);
        return crear(HttpStatus.BAD_REQUEST, mensaje, request);
    }

    
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> tipoIncorrecto(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        String mensaje = "Valor no valido para '" + e.getName() + "': " + e.getValue();
        log.warn("Rechazada: {}", mensaje);
        return crear(HttpStatus.BAD_REQUEST, mensaje, request);
    }

    
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> jsonInvalido(HttpMessageNotReadableException e, HttpServletRequest request) {
        log.warn("Rechazada: el cuerpo de la peticion no es un JSON valido");
        return crear(HttpStatus.BAD_REQUEST, "El cuerpo de la peticion no es un JSON valido", request);
    }

  
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Object> rutaNoExiste(NoResourceFoundException e, HttpServletRequest request) {
        log.warn("Rechazada: la ruta {} no existe", request.getRequestURI());
        return crear(HttpStatus.NOT_FOUND, "La ruta no existe", request);
    }

    
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public Map<String, Object> metodoNoPermitido(HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
        String mensaje = "El metodo " + e.getMethod() + " no esta permitido en esta ruta";
        log.warn("Rechazada: {}", mensaje);
        return crear(HttpStatus.METHOD_NOT_ALLOWED, mensaje, request);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, Object> errorInesperado(Exception e, HttpServletRequest request) {
        log.error("Error inesperado en {}", request.getRequestURI(), e);
        return crear(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrio un error inesperado", request);
    }

   
    private Map<String, Object> crear(HttpStatus status, String mensaje, HttpServletRequest request) {
        //LinkedHashMap respeta el orden en que se agregan los campos del JSON
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("timestamp", LocalDateTime.now());
        error.put("status", status.value());
        error.put("error", status.getReasonPhrase());
        error.put("mensaje", mensaje);
        error.put("ruta", request.getRequestURI());
        return error;
    }
}
