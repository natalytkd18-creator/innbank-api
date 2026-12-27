package com.innbank.innbank_api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.innbank.innbank_api.dto.SaldoConvertidoDto;
import com.innbank.innbank_api.service.implement.TipoCambioService;

@RestController
@RequestMapping("/api")
public class TipoCambioController {

    private final TipoCambioService tipoCambioService;

    public TipoCambioController(TipoCambioService tipoCambioService) {
        this.tipoCambioService = tipoCambioService;
    }

    //GET /api/cuentas/1/saldo?moneda=USD
    @GetMapping("/cuentas/{idCuenta}/saldo")
    public ResponseEntity<SaldoConvertidoDto> saldoEn(@PathVariable Long idCuenta,
            @RequestParam(defaultValue = "USD") String moneda) {
        return ResponseEntity.ok(tipoCambioService.saldoEn(idCuenta, moneda));
    }
}
