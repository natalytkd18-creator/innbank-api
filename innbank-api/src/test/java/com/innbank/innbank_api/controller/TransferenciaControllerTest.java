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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.innbank.innbank_api.dto.TransferenciaDtoRequest;
import com.innbank.innbank_api.dto.TransferenciaDtoResponse;
import com.innbank.innbank_api.service.implement.TransferenciaService;


@ExtendWith(MockitoExtension.class)
class TransferenciaControllerTest {

    @Mock
    private TransferenciaService transferenciaService;

    @InjectMocks
    private TransferenciaController transferenciaController;

    private MockMvc mockMvc;

    private static final String BODY_OK = """
            { "idCuentaOrigen": 1, "idCuentaDestino": 2, "monto": 100 }
            """;

    @BeforeEach
    void setUp() {
        
        mockMvc = MockMvcBuilders.standaloneSetup(transferenciaController)
                .setControllerAdvice(new ManejadorDeErrores())
                .build();
    }

    @Test
    @DisplayName("POST /api/transferencias exitosa responde 201")
    void transferenciaExitosa() throws Exception {
        when(transferenciaService.transferir(any(TransferenciaDtoRequest.class))).thenReturn(
                new TransferenciaDtoResponse(1L, new BigDecimal("400"), 2L, new BigDecimal("200"),
                        new BigDecimal("100"), LocalDateTime.now()));

        mockMvc.perform(post("/api/transferencias").contentType(MediaType.APPLICATION_JSON).content(BODY_OK))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idCuentaOrigen").value(1))
                .andExpect(jsonPath("$.saldoOrigen").value(400));
    }

    @Test
    @DisplayName("Saldo insuficiente responde 409 con el cuerpo de error")
    void saldoInsuficiente() throws Exception {
        when(transferenciaService.transferir(any(TransferenciaDtoRequest.class)))
                .thenThrow(new IllegalStateException("Saldo insuficiente"));

        mockMvc.perform(post("/api/transferencias").contentType(MediaType.APPLICATION_JSON).content(BODY_OK))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.mensaje").value("Saldo insuficiente"))
                .andExpect(jsonPath("$.ruta").value("/api/transferencias"));
    }

    @Test
    @DisplayName("Cuenta inexistente responde 404")
    void cuentaInexistente() throws Exception {
        when(transferenciaService.transferir(any(TransferenciaDtoRequest.class)))
                .thenThrow(new NoSuchElementException("No existe la cuenta 99"));

        mockMvc.perform(post("/api/transferencias").contentType(MediaType.APPLICATION_JSON).content(BODY_OK))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("Monto negativo responde 400 y no llama al service")
    void montoNegativo() throws Exception {
        String body = """
                { "idCuentaOrigen": 1, "idCuentaDestino": 2, "monto": -50 }
                """;

        mockMvc.perform(post("/api/transferencias").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(transferenciaService, never()).transferir(any());
    }
}
