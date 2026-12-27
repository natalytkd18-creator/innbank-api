package com.innbank.innbank_api.service.implement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.innbank.innbank_api.client.TipoCambioClient;
import com.innbank.innbank_api.dto.SaldoConvertidoDto;
import com.innbank.innbank_api.dto.TipoCambio;
import com.innbank.innbank_api.entity.ClienteEntity;
import com.innbank.innbank_api.entity.CuentaEntity;
import com.innbank.innbank_api.repository.CuentaRepository;


@ExtendWith(MockitoExtension.class)
class TipoCambioServiceTest {

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private TipoCambioClient tipoCambioClient;

    @InjectMocks
    private TipoCambioService tipoCambioService;

    private CuentaEntity cuenta;

    @BeforeEach
    void setUp() {
        ClienteEntity cliente = new ClienteEntity(1L, "Ana", "Lopez", "Ruiz", "5512345678", "ana@correo.com", "1234");
        cuenta = new CuentaEntity(cliente, "AHORRO", new BigDecimal("1000"));
        cuenta.setIdCuenta(1L);
    }

    @Test
    @DisplayName("Convierte el saldo de MXN a USD con el tipo de cambio de MockAPI")
    void convierteAUsd() {
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));
        when(tipoCambioClient.ultimo("MXN")).thenReturn(List.of(
                new TipoCambio("1", "MXN", Map.of("USD", new BigDecimal("0.055"), "EUR", new BigDecimal("0.051")))));

        SaldoConvertidoDto resultado = tipoCambioService.saldoEn(1L, "usd");

        assertEquals("USD", resultado.getMoneda());
        assertEquals(new BigDecimal("55.00"), resultado.getSaldoConvertido());
    }

    @Test
    @DisplayName("En MXN no llama a MockAPI")
    void mismaMoneda() {
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));

        SaldoConvertidoDto resultado = tipoCambioService.saldoEn(1L, "MXN");

        assertEquals(new BigDecimal("1000.00"), resultado.getSaldoConvertido());
        verify(tipoCambioClient, never()).ultimo(any());
    }

    @Test
    @DisplayName("Moneda que no existe en MockAPI lanza excepcion (400)")
    void monedaNoSoportada() {
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));
        when(tipoCambioClient.ultimo("MXN")).thenReturn(List.of(
                new TipoCambio("1", "MXN", Map.of("USD", new BigDecimal("0.055")))));

        assertThrows(IllegalArgumentException.class, () -> tipoCambioService.saldoEn(1L, "JPY"));
    }

    @Test
    @DisplayName("Cuenta inexistente lanza excepcion (404) sin llamar a MockAPI")
    void cuentaInexistente() {
        when(cuentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> tipoCambioService.saldoEn(99L, "USD"));
        verify(tipoCambioClient, never()).ultimo(any());
    }
}
