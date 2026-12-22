package com.innbank.innbank_api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferenciaDtoResponse {
    private Long idCuentaOrigen;
    private BigDecimal saldoOrigen;
    private Long idCuentaDestino;
    private BigDecimal saldoDestino;
    private BigDecimal monto;
    private LocalDateTime fecha;
}
