package com.innbank.innbank_api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoDto {
    private Long idMovimiento;
    private Long idCuenta;
    private String tipo;
    private BigDecimal monto;
    private LocalDateTime fecha;
}
