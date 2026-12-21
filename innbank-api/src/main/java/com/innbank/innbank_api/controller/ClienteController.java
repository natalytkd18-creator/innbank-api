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

import com.innbank.innbank_api.dto.ClienteDto;
import com.innbank.innbank_api.dto.ClienteDtoRequest;
import com.innbank.innbank_api.dto.DepositoDtoRequest;
import com.innbank.innbank_api.dto.DepositoDtoResponse;
import com.innbank.innbank_api.service.implement.ClienteService;

import jakarta.validation.Valid;


@RestController
@RequestMapping ("/api/v4")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping ("/clientes")
    public List<ClienteDto> readAllClientes(){
        return clienteService.readAllClientes();
    }

 
    @GetMapping("/clientes/{numero}")
    public ResponseEntity<ClienteDto> readByNumero(@PathVariable Long numero) {
        return ResponseEntity.ok(clienteService.readByNumero(numero));
    }

    
    @PostMapping("/clientes")
    public ResponseEntity<ClienteDto> create(@Valid @RequestBody ClienteDtoRequest cliente) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.create(cliente));
    }

  
    @GetMapping("/clientes/{numero}/cuentas")
    public ResponseEntity<List<DepositoDtoResponse>> readCuentas(@PathVariable Long numero) {
        return ResponseEntity.ok(clienteService.readCuentas(numero));
    }

  
    @PostMapping("/clientes/{numero}/cuentas")
    public ResponseEntity<DepositoDtoResponse> abrirCuenta(@PathVariable Long numero,
            @Valid @RequestBody DepositoDtoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.abrirCuenta(numero, request));
    }
}

