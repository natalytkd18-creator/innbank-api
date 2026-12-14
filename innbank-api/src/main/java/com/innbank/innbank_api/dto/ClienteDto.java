package com.innbank.innbank_api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@NoArgsConstructor
@AllArgsConstructor
@Data
public class ClienteDto {
    private Long idCliente;
    private String nombre;
    private String apellidoPaterno;
}
