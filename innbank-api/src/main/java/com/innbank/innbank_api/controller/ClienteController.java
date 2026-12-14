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
        ClienteDto cliente = clienteService.readByNumero(numero);
        if(cliente == null){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(cliente);
    }

    @PostMapping("/clientes")
    public ResponseEntity<ClienteDto> create(@RequestBody ClienteDtoRequest cliente) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.create(cliente));
    }

    
    @GetMapping("/clientes/{numero}/cuentas")
public ResponseEntity<List<DepositoDtoResponse>> readCuentas(@PathVariable Long numero) {
        List<DepositoDtoResponse> cuentas = clienteService.readCuentas(numero);
        if(cuentas == null){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(cuentas);
    }

    
    @PostMapping("/clientes/{numero}/cuentas")
    public ResponseEntity<?> abrirCuenta(@PathVariable Long numero, @RequestBody DepositoDtoRequest request) {
        try {
            DepositoDtoResponse cuenta = clienteService.abrirCuenta(numero, request);
            if(cuenta == null){
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(cuenta);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

