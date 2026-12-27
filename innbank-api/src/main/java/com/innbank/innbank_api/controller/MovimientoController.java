package com.innbank.innbank_api.controller;

import java.time.LocalDate;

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
import com.innbank.innbank_api.dto.ErrorDto;
import com.innbank.innbank_api.dto.MovimientoDto;
import com.innbank.innbank_api.dto.RetiroDtoRequest;
import com.innbank.innbank_api.dto.RetiroDtoResponse;
import com.innbank.innbank_api.service.IMovimientoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Movimientos", description = "Depositos, retiros e historial de una cuenta")
@RestController
@RequestMapping("/api")
public class MovimientoController {

    private final IMovimientoService movimientoService;

    public MovimientoController(IMovimientoService movimientoService) {
        this.movimientoService = movimientoService;
    }

    @Operation(summary = "Deposita dinero en una cuenta")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Deposito registrado"),
        @ApiResponse(responseCode = "400", description = "Monto vacio o menor o igual a 0",
                content = @Content(schema = @Schema(implementation = ErrorDto.class))),
        @ApiResponse(responseCode = "404", description = "La cuenta no existe",
                content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping("/cuentas/{idCuenta}/depositos")
    public ResponseEntity<DepositoDtoResponse> depositar(@PathVariable Long idCuenta,
            @Valid @RequestBody DepositoDtoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movimientoService.depositar(idCuenta, request));
    }

    @Operation(summary = "Retira dinero de una cuenta")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Retiro registrado"),
        @ApiResponse(responseCode = "400", description = "Monto vacio o menor o igual a 0",
                content = @Content(schema = @Schema(implementation = ErrorDto.class))),
        @ApiResponse(responseCode = "404", description = "La cuenta no existe",
                content = @Content(schema = @Schema(implementation = ErrorDto.class))),
        @ApiResponse(responseCode = "409", description = "Saldo insuficiente",
                content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping("/cuentas/{idCuenta}/retiros")
    public ResponseEntity<RetiroDtoResponse> retirar(@PathVariable Long idCuenta,
            @Valid @RequestBody RetiroDtoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movimientoService.retirar(idCuenta, request));
    }

    @Operation(summary = "Historial de movimientos entre dos fechas, paginado (maximo 50 por pagina)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pagina de movimientos, del mas reciente al mas antiguo"),
        @ApiResponse(responseCode = "400", description = "Falta una fecha, formato invalido o desde es posterior a hasta",
                content = @Content(schema = @Schema(implementation = ErrorDto.class))),
        @ApiResponse(responseCode = "404", description = "La cuenta no existe",
                content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping("/cuentas/{idCuenta}/movimientos")
    public ResponseEntity<Page<MovimientoDto>> historial(
            @PathVariable Long idCuenta,
            @Parameter(description = "Fecha inicial (AAAA-MM-DD)", example = "2026-12-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Fecha final (AAAA-MM-DD)", example = "2026-12-31")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @PageableDefault(size = 10, sort = "fecha", direction = Sort.Direction.DESC) Pageable p) {
        return ResponseEntity.ok(movimientoService.historial(idCuenta, desde, hasta, p));
    }
}

