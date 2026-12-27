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
import com.innbank.innbank_api.dto.ErrorDto;
import com.innbank.innbank_api.service.implement.CuentaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Cuentas", description = "Cuentas de cada cliente")
@RestController
@RequestMapping("/api/v4")
public class CuentaController {

    private final CuentaService cuentaService;

    public CuentaController(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    @Operation(summary = "Lista las cuentas de un cliente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cuentas del cliente"),
        @ApiResponse(responseCode = "404", description = "El cliente no existe",
                content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping("/clientes/{numero}/cuentas")
    public ResponseEntity<List<CuentaDto>> readCuentas(@PathVariable Long numero) {
        return ResponseEntity.ok(cuentaService.readCuentas(numero));
    }

    @Operation(summary = "Abre una cuenta AHORRO o CORRIENTE con saldo 0")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Cuenta creada"),
        @ApiResponse(responseCode = "400", description = "Tipo de cuenta invalido",
                content = @Content(schema = @Schema(implementation = ErrorDto.class))),
        @ApiResponse(responseCode = "404", description = "El cliente no existe",
                content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping("/clientes/{numero}/cuentas")
    public ResponseEntity<CuentaDto> abrirCuenta(@PathVariable Long numero,
            @Valid @RequestBody CuentaDtoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cuentaService.abrirCuenta(numero, request));
    }
}