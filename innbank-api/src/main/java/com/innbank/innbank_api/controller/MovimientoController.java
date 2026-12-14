package com.innbank.innbank_api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.innbank.innbank_api.dto.DepositoDtoRequest;
import com.innbank.innbank_api.dto.DepositoDtoResponse;
import com.innbank.innbank_api.service.implement.MovimientoService;

@RestController
@RequestMapping("/api")
public class MovimientoController {

    private final MovimientoService movimientoService;

    public MovimientoController(MovimientoService movimientoService) {
        this.movimientoService = movimientoService;
    }

    
    @PostMapping("/cuentas/{idCuenta}/depositos")
    public ResponseEntity<?> depositar(@PathVariable Long idCuenta, @RequestBody DepositoDtoRequest request) {
        try {
            DepositoDtoResponse deposito = movimientoService.depositar(idCuenta, request);
            if(deposito == null){
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(deposito);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    
    
    @PostMapping("/cuentas/{idCuenta}/retiros")
    public ResponseEntity<?> retirar(@PathVariable Long idCuenta, @RequestBody DepositoDtoRequest request) {
        try {
            DepositoDtoResponse retiro = movimientoService.retirar(idCuenta, request);
            if(retiro == null){
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(retiro);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    
    @PostMapping("/transferencias")
    public ResponseEntity<?> transferir(@RequestBody DepositoDtoRequest request) {
        try {
            List<DepositoDtoResponse> movimientos = movimientoService.transferir(request);
            if(movimientos == null){
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(movimientos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }
}