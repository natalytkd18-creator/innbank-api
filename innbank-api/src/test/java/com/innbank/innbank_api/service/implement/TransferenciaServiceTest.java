package com.innbank.innbank_api.service.implement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.innbank.innbank_api.dto.TransferenciaDtoRequest;
import com.innbank.innbank_api.dto.TransferenciaDtoResponse;
import com.innbank.innbank_api.entity.ClienteEntity;
import com.innbank.innbank_api.entity.CuentaEntity;
import com.innbank.innbank_api.entity.MovimientoEntity;
import com.innbank.innbank_api.repository.CuentaRepository;
import com.innbank.innbank_api.repository.MovimientoRepository;



@ExtendWith(MockitoExtension.class)
class TransferenciaServiceTest {

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private MovimientoRepository movimientoRepository;


    @InjectMocks
    private TransferenciaService transferenciaService;

    private CuentaEntity origen;
    private CuentaEntity destino;


    @BeforeEach
    void setUp() {
        ClienteEntity cliente = new ClienteEntity(1L, "Ana", "Lopez", "Ruiz", "5512345678", "ana@correo.com", "1234");

        origen = new CuentaEntity(cliente, "AHORRO", new BigDecimal("500"));
        origen.setIdCuenta(1L);

        destino = new CuentaEntity(cliente, "CORRIENTE", new BigDecimal("100"));
        destino.setIdCuenta(2L);
    }

    @Test
    @DisplayName("Transferencia exitosa: mueve el saldo y guarda 2 movimientos")
    void transferenciaExitosa() {
       
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(origen));
        when(cuentaRepository.findById(2L)).thenReturn(Optional.of(destino));

        TransferenciaDtoResponse resultado =
                transferenciaService.transferir(new TransferenciaDtoRequest(1L, 2L, new BigDecimal("200")));

        
        assertEquals(0, new BigDecimal("300").compareTo(resultado.getSaldoOrigen()));
        assertEquals(0, new BigDecimal("300").compareTo(resultado.getSaldoDestino()));
        verify(movimientoRepository, times(2)).save(any(MovimientoEntity.class));
    }

    @Test
    @DisplayName("Saldo insuficiente: lanza excepcion y no guarda nada")
    void saldoInsuficiente() {
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(origen));
        when(cuentaRepository.findById(2L)).thenReturn(Optional.of(destino));

        assertThrows(IllegalStateException.class,
                () -> transferenciaService.transferir(new TransferenciaDtoRequest(1L, 2L, new BigDecimal("999"))));

        
        assertEquals(0, new BigDecimal("500").compareTo(origen.getSaldo()));
        assertEquals(0, new BigDecimal("100").compareTo(destino.getSaldo()));
        verify(movimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Cuenta inexistente: lanza excepcion y no guarda nada")
    void cuentaInexistente() {
        when(cuentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> transferenciaService.transferir(new TransferenciaDtoRequest(99L, 2L, new BigDecimal("100"))));

        verify(movimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Misma cuenta de origen y destino: lanza excepcion y no guarda nada")
    void mismaCuenta() {
        assertThrows(IllegalArgumentException.class,
                () -> transferenciaService.transferir(new TransferenciaDtoRequest(1L, 1L, new BigDecimal("100"))));

        
        verify(cuentaRepository, never()).findById(any());
        verify(movimientoRepository, never()).save(any());
    }
}
