package com.innbank.innbank_api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.innbank.innbank_api.dto.ClienteDto;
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
    

}
