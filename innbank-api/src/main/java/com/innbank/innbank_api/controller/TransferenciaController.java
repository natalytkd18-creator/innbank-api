package com.innbank.innbank_api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.innbank.innbank_api.dto.TransferenciaDtoRequest;
import com.innbank.innbank_api.dto.TransferenciaDtoResponse;
import com.innbank.innbank_api.service.implement.TransferenciaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class TransferenciaController {

    private final TransferenciaService transferenciaService;

    public TransferenciaController(TransferenciaService transferenciaService) {
        this.transferenciaService = transferenciaService;
    }

    
    @PostMapping("/transferencias")
    public ResponseEntity<TransferenciaDtoResponse> transferir(@Valid @RequestBody TransferenciaDtoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transferenciaService.transferir(request));
    }
}
