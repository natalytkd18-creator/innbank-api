package com.innbank.innbank_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class CuentaDtoRequest {
    @NotBlank(message = "El tipo de cuenta es obligatorio")
    @Pattern(regexp = "(?i)AHORRO|CORRIENTE", message = "El tipo debe ser AHORRO o CORRIENTE")
    private String tipo;
}
