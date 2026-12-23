package com.innbank.innbank_api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.innbank.innbank_api.dto.TransferenciaDtoRequest;
import com.innbank.innbank_api.dto.TransferenciaDtoResponse;
import com.innbank.innbank_api.service.implement.TransferenciaService;


@WebMvcTest(TransferenciaController.class)
class TransferenciaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransferenciaService transferenciaService;

    private static final String URL = "/api/transferencias";

    private static final String BODY_OK = """
            { "idCuentaOrigen": 1, "idCuentaDestino": 2, "monto": 100 }
            """;

    @Test
    @DisplayName("201: transferencia exitosa")
    void transferenciaExitosa() throws Exception {
        when(transferenciaService.transferir(any(TransferenciaDtoRequest.class))).thenReturn(
                new TransferenciaDtoResponse(1L, new BigDecimal("400"), 2L, new BigDecimal("200"),
                        new BigDecimal("100"), LocalDateTime.now()));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(BODY_OK))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idCuentaOrigen").value(1))
                .andExpect(jsonPath("$.saldoOrigen").value(400))
                .andExpect(jsonPath("$.idCuentaDestino").value(2))
                .andExpect(jsonPath("$.saldoDestino").value(200));
    }

    @Test
    @DisplayName("400: monto negativo no pasa Bean Validation y no llama al service")
    void montoNegativo() throws Exception {
        String body = """
                { "idCuentaOrigen": 1, "idCuentaDestino": 2, "monto": -50 }
                """;

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.ruta").value(URL));

        verify(transferenciaService, never()).transferir(any());
    }

    @Test
    @DisplayName("400: faltan campos obligatorios")
    void camposFaltantes() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(transferenciaService, never()).transferir(any());
    }

    @Test
    @DisplayName("400: misma cuenta de origen y destino")
    void mismaCuenta() throws Exception {
        when(transferenciaService.transferir(any(TransferenciaDtoRequest.class)))
                .thenThrow(new IllegalArgumentException("La cuenta origen y destino no pueden ser la misma"));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(BODY_OK))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("La cuenta origen y destino no pueden ser la misma"));
    }

    @Test
    @DisplayName("409: saldo insuficiente con el cuerpo de error completo")
    void saldoInsuficiente() throws Exception {
        when(transferenciaService.transferir(any(TransferenciaDtoRequest.class)))
                .thenThrow(new IllegalStateException("Saldo insuficiente"));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(BODY_OK))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.mensaje").value("Saldo insuficiente"))
                .andExpect(jsonPath("$.ruta").value(URL));
    }

    @Test
    @DisplayName("404: cuenta inexistente")
    void cuentaInexistente() throws Exception {
        when(transferenciaService.transferir(any(TransferenciaDtoRequest.class)))
                .thenThrow(new NoSuchElementException("No existe la cuenta 99"));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(BODY_OK))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}