package com.innbank.innbank_api.service.implement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.innbank.innbank_api.dto.CuentaDto;
import com.innbank.innbank_api.dto.CuentaDtoRequest;
import com.innbank.innbank_api.entity.ClienteEntity;
import com.innbank.innbank_api.entity.CuentaEntity;
import com.innbank.innbank_api.repository.ClienteRepository;
import com.innbank.innbank_api.repository.CuentaRepository;

@ExtendWith(MockitoExtension.class)
class CuentaServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private CuentaRepository cuentaRepository;

    @InjectMocks
    private CuentaService cuentaService;

    private final ClienteEntity ana =
            new ClienteEntity(1L, "Ana", "Lopez", "Ruiz", "5512345678", "ana@correo.com", "1234");

    @Test
    @DisplayName("Lista las cuentas de un cliente")
    void listarCuentas() {
        CuentaEntity cuenta = new CuentaEntity(ana, "AHORRO", new BigDecimal("500"));
        cuenta.setIdCuenta(10L);
        when(clienteRepository.existsById(1L)).thenReturn(true);
        when(cuentaRepository.findByCliente_IdCliente(1L)).thenReturn(List.of(cuenta));

        List<CuentaDto> resultado = cuentaService.readCuentas(1L);

        assertEquals(1, resultado.size());
        assertEquals(10L, resultado.get(0).getIdCuenta());
    }

    @Test
    @DisplayName("Cuentas de un cliente inexistente lanza excepcion (404)")
    void cuentasClienteInexistente() {
        when(clienteRepository.existsById(99L)).thenReturn(false);

        assertThrows(NoSuchElementException.class, () -> cuentaService.readCuentas(99L));
    }

    @Test
    @DisplayName("Abre una cuenta con saldo 0 y el tipo en mayusculas")
    void abrirCuenta() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(ana));
        when(cuentaRepository.save(any(CuentaEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        CuentaDto nueva = cuentaService.abrirCuenta(1L, new CuentaDtoRequest("ahorro"));

        assertEquals("AHORRO", nueva.getTipo());
        assertEquals(0, BigDecimal.ZERO.compareTo(nueva.getSaldo()));
    }

    @Test
    @DisplayName("Abrir cuenta a un cliente inexistente lanza excepcion y no guarda")
    void abrirCuentaClienteInexistente() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> cuentaService.abrirCuenta(99L, new CuentaDtoRequest("AHORRO")));
        verify(cuentaRepository, never()).save(any());
    }
}
