package com.innbank.innbank_api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DepositoDtoResponse {
    private Long idMovimiento;
    private Long idCuenta;
    private BigDecimal monto;
    private BigDecimal saldoActual;
    private LocalDateTime fecha;
}
