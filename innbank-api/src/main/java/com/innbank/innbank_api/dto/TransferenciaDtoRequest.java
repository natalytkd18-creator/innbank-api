package com.innbank.innbank_api.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferenciaDtoRequest {
    @NotNull(message = "La cuenta origen es obligatoria")
    @Positive(message = "La cuenta origen no es valida")
    private Long idCuentaOrigen;

    @NotNull(message = "La cuenta destino es obligatoria")
    @Positive(message = "La cuenta destino no es valida")
    private Long idCuentaDestino;

    @NotNull(message = "El monto es obligatorio")
    @Positive(message = "El monto debe ser mayor a 0")
    private BigDecimal monto;
}
