package com.innbank.innbank_api.controller;

import java.time.LocalDate;
import java.util.List;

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
    @GetMapping("/cuentas/{numero}/movimientos")
    public ResponseEntity<?> historial(
            @PathVariable Long numero,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @PageableDefault(size = 10, sort = "fecha", direction = Sort.Direction.DESC) Pageable p) {
        try {
            Page<DepositoDtoResponse> pagina = movimientoService.historial(numero, desde, hasta, p);
            if(pagina == null){
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(pagina);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}