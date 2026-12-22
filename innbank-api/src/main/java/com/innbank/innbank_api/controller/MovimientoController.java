package com.innbank.innbank_api.controller;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.innbank.innbank_api.dto.DepositoDtoRequest;
import com.innbank.innbank_api.dto.DepositoDtoResponse;
import com.innbank.innbank_api.dto.MovimientoDto;
import com.innbank.innbank_api.dto.RetiroDtoRequest;
import com.innbank.innbank_api.dto.RetiroDtoResponse;
import com.innbank.innbank_api.service.IMovimientoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class MovimientoController {

    private final IMovimientoService movimientoService;

    public MovimientoController(IMovimientoService movimientoService) {
        this.movimientoService = movimientoService;
    }

    @PostMapping("/cuentas/{idCuenta}/depositos")
    public ResponseEntity<DepositoDtoResponse> depositar(@PathVariable Long idCuenta,
            @Valid @RequestBody DepositoDtoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movimientoService.depositar(idCuenta, request));
    }

    @PostMapping("/cuentas/{idCuenta}/retiros")
    public ResponseEntity<RetiroDtoResponse> retirar(@PathVariable Long idCuenta,
            @Valid @RequestBody RetiroDtoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movimientoService.retirar(idCuenta, request));
    }

    @GetMapping("/cuentas/{idCuenta}/movimientos")
    public ResponseEntity<Page<MovimientoDto>> historial(
            @PathVariable Long idCuenta,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @PageableDefault(size = 10, sort = "fecha", direction = Sort.Direction.DESC) Pageable p) {
        return ResponseEntity.ok(movimientoService.historial(idCuenta, desde, hasta, p));
    }
}

