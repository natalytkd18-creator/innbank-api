package com.innbank.innbank_api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@NoArgsConstructor
@AllArgsConstructor 
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DepositoDtoResponse {
    private Long idCuenta;
    private Long numeroCliente;
    private String tipo;
    private BigDecimal saldo;
    private Long idMovimiento;
    private BigDecimal monto;
    private LocalDateTime fecha;

    
    public DepositoDtoResponse(Long idCuenta, Long numeroCliente, String tipo, BigDecimal saldo) {
        this.idCuenta = idCuenta;
        this.numeroCliente = numeroCliente;
        this.tipo = tipo;
        this.saldo = saldo;
    }
}