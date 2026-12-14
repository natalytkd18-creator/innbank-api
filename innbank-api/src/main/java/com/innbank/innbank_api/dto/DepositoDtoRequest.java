package com.innbank.innbank_api.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@NoArgsConstructor
@AllArgsConstructor
@Data
public class DepositoDtoRequest {
    private String tipo;
    private BigDecimal monto;
    private Long idCuentaOrigen;
    private Long idCuentaDestino;
}