package com.innbank.innbank_api.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaldoConvertidoDto {
    private Long idCuenta;
    private BigDecimal saldoMxn;
    private String moneda;
    private BigDecimal tipoCambio;
    private BigDecimal saldoConvertido;
}
