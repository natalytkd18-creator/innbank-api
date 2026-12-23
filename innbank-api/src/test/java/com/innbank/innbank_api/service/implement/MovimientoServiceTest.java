package com.innbank.innbank_api.service.implement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.innbank.innbank_api.dto.DepositoDtoRequest;
import com.innbank.innbank_api.dto.DepositoDtoResponse;
import com.innbank.innbank_api.dto.MovimientoDto;
import com.innbank.innbank_api.dto.RetiroDtoRequest;
import com.innbank.innbank_api.dto.RetiroDtoResponse;
import com.innbank.innbank_api.entity.ClienteEntity;
import com.innbank.innbank_api.entity.CuentaEntity;
import com.innbank.innbank_api.entity.MovimientoEntity;
import com.innbank.innbank_api.repository.CuentaRepository;
import com.innbank.innbank_api.repository.MovimientoRepository;


@ExtendWith(MockitoExtension.class)
class MovimientoServiceTest {

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private MovimientoRepository movimientoRepository;

    @InjectMocks
    private MovimientoService movimientoService;

    private CuentaEntity cuenta;

    @BeforeEach
    void setUp() {
        ClienteEntity cliente = new ClienteEntity(1L, "Ana", "Lopez", "Ruiz", "5512345678", "ana@correo.com", "1234");
        cuenta = new CuentaEntity(cliente, "AHORRO", new BigDecimal("500"));
        cuenta.setIdCuenta(1L);
    }

    @Test
    @DisplayName("Deposito exitoso: suma al saldo y guarda el movimiento")
    void depositoExitoso() {
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));
        
        when(movimientoRepository.save(any(MovimientoEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        DepositoDtoResponse resultado = movimientoService.depositar(1L, new DepositoDtoRequest(new BigDecimal("200")));

        assertEquals(0, new BigDecimal("700").compareTo(resultado.getSaldoActual()));
        verify(movimientoRepository, times(1)).save(any(MovimientoEntity.class));
    }

    @Test
    @DisplayName("Retiro exitoso: resta al saldo y guarda el movimiento")
    void retiroExitoso() {
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));
        when(movimientoRepository.save(any(MovimientoEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        RetiroDtoResponse resultado = movimientoService.retirar(1L, new RetiroDtoRequest(new BigDecimal("200")));

        assertEquals(0, new BigDecimal("300").compareTo(resultado.getSaldoActual()));
        verify(movimientoRepository, times(1)).save(any(MovimientoEntity.class));
    }

    @Test
    @DisplayName("Retiro con saldo insuficiente: lanza excepcion y no guarda nada")
    void retiroSaldoInsuficiente() {
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));

        assertThrows(IllegalStateException.class,
                () -> movimientoService.retirar(1L, new RetiroDtoRequest(new BigDecimal("999"))));

        assertEquals(0, new BigDecimal("500").compareTo(cuenta.getSaldo()));
        verify(movimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deposito en cuenta inexistente: lanza excepcion y no guarda nada")
    void depositoCuentaInexistente() {
        when(cuentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> movimientoService.depositar(99L, new DepositoDtoRequest(new BigDecimal("100"))));

        verify(movimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Historial: convierte los movimientos y limita el tamano de pagina a 50")
    void historial() {
        MovimientoEntity mov = new MovimientoEntity(cuenta, "DEPOSITO", new BigDecimal("100"),
                LocalDateTime.of(2026, 12, 10, 9, 0));
        mov.setIdMovimiento(5L);
        when(cuentaRepository.existsById(1L)).thenReturn(true);
        when(movimientoRepository.findByCuenta_IdCuentaAndFechaBetween(eq(1L), any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of(mov)));

        Page<MovimientoDto> resultado = movimientoService.historial(1L,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), PageRequest.of(0, 100));

        assertEquals(1, resultado.getTotalElements());
        assertEquals("DEPOSITO", resultado.getContent().get(0).getTipo());
        
        verify(movimientoRepository).findByCuenta_IdCuentaAndFechaBetween(eq(1L), any(), any(),
                argThat(p -> p.getPageSize() == 50));
    }

    @Test
    @DisplayName("Historial con fechas al reves lanza excepcion (400)")
    void historialFechasAlReves() {
        assertThrows(IllegalArgumentException.class, () -> movimientoService.historial(1L,
                LocalDate.of(2026, 12, 31), LocalDate.of(2026, 12, 1), PageRequest.of(0, 10)));
    }

    @Test
    @DisplayName("Historial de cuenta inexistente lanza excepcion (404)")
    void historialCuentaInexistente() {
        when(cuentaRepository.existsById(99L)).thenReturn(false);

        assertThrows(NoSuchElementException.class, () -> movimientoService.historial(99L,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), PageRequest.of(0, 10)));
    }
}