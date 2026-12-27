package com.innbank.innbank_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

//Datos generales que aparecen arriba en Swagger UI (http://localhost:8080/swagger-ui.html)
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI innbankOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Innbank API")
                .version("v4.0")
                .description("API REST de un banco: clientes, cuentas, depositos, retiros, "
                        + "transferencias (todo o nada) e historial de movimientos. "
                        + "Todos los errores regresan el mismo formato: timestamp, status, error, mensaje y ruta.")
                .contact(new Contact().name("Nataly Salgado")));
    }
}
