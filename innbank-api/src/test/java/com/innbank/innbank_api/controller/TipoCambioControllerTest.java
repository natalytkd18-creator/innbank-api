package com.innbank.innbank_api.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.innbank.innbank_api.dto.SaldoConvertidoDto;
import com.innbank.innbank_api.service.implement.TipoCambioService;

import feign.FeignException;

@WebMvcTest(TipoCambioController.class)
class TipoCambioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TipoCambioService tipoCambioService;

    @Test
    @DisplayName("200: saldo en dolares")
    void saldoEnDolares() throws Exception {
        when(tipoCambioService.saldoEn(1L, "USD")).thenReturn(new SaldoConvertidoDto(
                1L, new BigDecimal("1000"), "USD", new BigDecimal("0.055"), new BigDecimal("55.00")));

        mockMvc.perform(get("/api/cuentas/1/saldo").param("moneda", "USD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.moneda").value("USD"))
                .andExpect(jsonPath("$.saldoConvertido").value(55.0));
    }

    @Test
    @DisplayName("Sin ?moneda usa USD por defecto")
    void monedaPorDefecto() throws Exception {
        when(tipoCambioService.saldoEn(1L, "USD")).thenReturn(new SaldoConvertidoDto(
                1L, new BigDecimal("1000"), "USD", new BigDecimal("0.055"), new BigDecimal("55.00")));

        mockMvc.perform(get("/api/cuentas/1/saldo"))
                .andExpect(status().isOk());

        verify(tipoCambioService).saldoEn(1L, "USD");
    }

    @Test
    @DisplayName("503: el API de tipo de cambio fallo, con el formato de error de la HU-08")
    void apiExternoFalla() throws Exception {
        when(tipoCambioService.saldoEn(1L, "USD")).thenThrow(mock(FeignException.class));

        mockMvc.perform(get("/api/cuentas/1/saldo").param("moneda", "USD"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.error").value("Service Unavailable"))
                .andExpect(jsonPath("$.mensaje").value("El servicio de tipo de cambio no esta disponible"))
                .andExpect(jsonPath("$.ruta").value("/api/cuentas/1/saldo"));
    }

    @Test
    @DisplayName("400: moneda no soportada")
    void monedaNoSoportada() throws Exception {
        when(tipoCambioService.saldoEn(1L, "JPY")).thenThrow(new IllegalArgumentException("Moneda no soportada: JPY"));

        mockMvc.perform(get("/api/cuentas/1/saldo").param("moneda", "JPY"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Moneda no soportada: JPY"));
    }

    @Test
    @DisplayName("404: la cuenta no existe")
    void cuentaInexistente() throws Exception {
        when(tipoCambioService.saldoEn(99L, "USD")).thenThrow(new NoSuchElementException("No existe la cuenta 99"));

        mockMvc.perform(get("/api/cuentas/99/saldo").param("moneda", "USD"))
                .andExpect(status().isNotFound());
    }
}
