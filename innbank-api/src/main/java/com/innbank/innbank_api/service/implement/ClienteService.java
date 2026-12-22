package com.innbank.innbank_api.service.implement;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;

import com.innbank.innbank_api.dto.ClienteDto;
import com.innbank.innbank_api.dto.ClienteDtoRequest;
import com.innbank.innbank_api.entity.ClienteEntity;
import com.innbank.innbank_api.repository.ClienteRepository;
import com.innbank.innbank_api.service.IClienteService;

@Service
public class ClienteService implements IClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Override
    public List<ClienteDto> readAllClientes() {
        return clienteRepository.findAll().stream().map(cliente -> convertirADto(cliente)).toList();
    }

    //404 si no existe
    @Override
    public ClienteDto readByNumero(Long numero) {
        ClienteEntity cliente = clienteRepository.findById(numero)
            .orElseThrow(() -> new NoSuchElementException("No existe el cliente " + numero));
        return convertirADto(cliente);
    }

    @Override
    public ClienteDto create(ClienteDtoRequest request) {
        ClienteEntity nuevo = new ClienteEntity(null, request.getNombre(), request.getApellidoPaterno(),
                request.getApellidoMaterno(), request.getTelefono(), request.getCorreo(), request.getPin());
        return convertirADto(clienteRepository.save(nuevo));
    }

    private ClienteDto convertirADto(ClienteEntity cliente) {
        return new ClienteDto(cliente.getIdCliente(), cliente.getNombre(), cliente.getApellidoPaterno());
    }
}