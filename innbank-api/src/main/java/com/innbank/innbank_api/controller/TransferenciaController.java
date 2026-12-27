package com.innbank.innbank_api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.innbank.innbank_api.dto.ErrorDto;
import com.innbank.innbank_api.dto.TransferenciaDtoRequest;
import com.innbank.innbank_api.dto.TransferenciaDtoResponse;
import com.innbank.innbank_api.service.implement.TransferenciaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Transferencias", description = "Transferencias entre cuentas (todo o nada)")
@RestController
@RequestMapping("/api")
public class TransferenciaController {

    private final TransferenciaService transferenciaService;

    public TransferenciaController(TransferenciaService transferenciaService) {
        this.transferenciaService = transferenciaService;
    }

    @Operation(summary = "Transfiere dinero de una cuenta a otra",
            description = "Si algo falla no se guarda ningun movimiento (rollback).")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Transferencia realizada"),
        @ApiResponse(responseCode = "400", description = "Datos invalidos o misma cuenta de origen y destino",
                content = @Content(schema = @Schema(implementation = ErrorDto.class))),
        @ApiResponse(responseCode = "404", description = "La cuenta de origen o destino no existe",
                content = @Content(schema = @Schema(implementation = ErrorDto.class))),
        @ApiResponse(responseCode = "409", description = "Saldo insuficiente en la cuenta de origen",
                content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping("/transferencias")
    public ResponseEntity<TransferenciaDtoResponse> transferir(@Valid @RequestBody TransferenciaDtoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transferenciaService.transferir(request));
    }
}
