package com.innbank.innbank_api.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@NoArgsConstructor
@AllArgsConstructor
@Data
public class DepositoDtoRequest {
    @Pattern(regexp = "(?i)AHORRO|CORRIENTE", message = "el tipo debe ser AHORRO o CORRIENTE")
    private String tipo;

    @Positive(message = "el monto debe ser mayor a 0")
    private BigDecimal monto;

    @Positive(message = "idCuentaOrigen debe ser mayor a 0")
    private Long idCuentaOrigen;

    @Positive(message = "idCuentaDestino debe ser mayor a 0")
    private Long idCuentaDestino;
}
