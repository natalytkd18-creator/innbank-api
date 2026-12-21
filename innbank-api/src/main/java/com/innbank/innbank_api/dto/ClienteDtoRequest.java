package com.innbank.innbank_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@NoArgsConstructor
@AllArgsConstructor
@Data
public class ClienteDtoRequest {
    @NotBlank(message = "el nombre es obligatorio")
    private String nombre;

    @NotBlank(message = "el apellido paterno es obligatorio")
    private String apellidoPaterno;

    private String apellidoMaterno; 

    @NotBlank(message = "el telefono es obligatorio")
    @Pattern(regexp = "\\d{10}", message = "el telefono debe tener 10 digitos")
    private String telefono;

    @NotBlank(message = "el correo es obligatorio")
    @Email(message = "no es un correo valido")
    private String correo;

    @NotBlank(message = "el pin es obligatorio")
    @Pattern(regexp = "\\d{4}", message = "el pin debe tener 4 digitos")
    private String pin;
}