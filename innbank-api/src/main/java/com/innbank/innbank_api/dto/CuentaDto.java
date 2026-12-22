package com.innbank.innbank_api.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class CuentaDto {
    private Long idCuenta;
    private Long numeroCliente;
    private String tipo;
    private BigDecimal saldo;
}
