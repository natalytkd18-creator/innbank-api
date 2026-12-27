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
import com.innbank.innbank_api.dto.ErrorDto;
import com.innbank.innbank_api.service.IClienteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Clientes", description = "Registro y consulta de clientes")
@RestController
@RequestMapping("/api/v4")
public class ClienteController {

    private final IClienteService clienteService;

    public ClienteController(IClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @Operation(summary = "Lista todos los clientes")
    @ApiResponse(responseCode = "200", description = "Lista de clientes")
    @GetMapping("/clientes")
    public List<ClienteDto> readAllClientes() {
        return clienteService.readAllClientes();
    }

    @Operation(summary = "Busca un cliente por su numero")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cliente encontrado"),
        @ApiResponse(responseCode = "404", description = "El cliente no existe",
                content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping("/clientes/{numero}")
    public ResponseEntity<ClienteDto> readByNumero(@PathVariable Long numero) {
        return ResponseEntity.ok(clienteService.readByNumero(numero));
    }

    @Operation(summary = "Registra un cliente")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Cliente creado"),
        @ApiResponse(responseCode = "400", description = "Datos invalidos (nombre vacio, correo, telefono de 10 digitos, pin de 4 digitos)",
                content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping("/clientes")
    public ResponseEntity<ClienteDto> create(@Valid @RequestBody ClienteDtoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.create(request));
    }
}