package com.innbank.innbank_api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.innbank.innbank_api.dto.CuentaDto;
import com.innbank.innbank_api.dto.CuentaDtoRequest;
import com.innbank.innbank_api.service.implement.CuentaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v4")
public class CuentaController {

    private final CuentaService cuentaService;

    public CuentaController(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    @GetMapping("/clientes/{numero}/cuentas")
    public ResponseEntity<List<CuentaDto>> readCuentas(@PathVariable Long numero) {
        return ResponseEntity.ok(cuentaService.readCuentas(numero));
    }

    @PostMapping("/clientes/{numero}/cuentas")
    public ResponseEntity<CuentaDto> abrirCuenta(@PathVariable Long numero,
            @Valid @RequestBody CuentaDtoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cuentaService.abrirCuenta(numero, request));
    }
}
