package com.innbank.innbank_api.service.implement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.innbank.innbank_api.dto.ClienteDto;
import com.innbank.innbank_api.dto.ClienteDtoRequest;
import com.innbank.innbank_api.entity.ClienteEntity;
import com.innbank.innbank_api.repository.ClienteRepository;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    private final ClienteEntity ana =
            new ClienteEntity(1L, "Ana", "Lopez", "Ruiz", "5512345678", "ana@correo.com", "1234");

    @Test
    @DisplayName("Lista todos los clientes")
    void listarClientes() {
        when(clienteRepository.findAll()).thenReturn(List.of(ana));

        List<ClienteDto> resultado = clienteService.readAllClientes();

        assertEquals(1, resultado.size());
        assertEquals("Ana", resultado.get(0).getNombre());
    }

    @Test
    @DisplayName("Busca un cliente que existe")
    void buscarCliente() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(ana));

        assertEquals(1L, clienteService.readByNumero(1L).getIdCliente());
    }

    @Test
    @DisplayName("Cliente inexistente lanza excepcion (404)")
    void clienteInexistente() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> clienteService.readByNumero(99L));
    }

    @Test
    @DisplayName("Registra un cliente")
    void crearCliente() {
        when(clienteRepository.save(any(ClienteEntity.class))).thenReturn(ana);

        ClienteDto creado = clienteService.create(
                new ClienteDtoRequest("Ana", "Lopez", "Ruiz", "5512345678", "ana@correo.com", "1234"));

        assertEquals(1L, creado.getIdCliente());
    }
}
