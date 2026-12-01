package com.innbank.innbank_api.service.implement;

import java.util.List;

import org.springframework.stereotype.Service;

import com.innbank.innbank_api.dto.ClienteDto;
import com.innbank.innbank_api.repository.ClienteRepository;
import com.innbank.innbank_api.service.IClienteService;
@Service 
public class ClienteService implements IClienteService{
 //inyeccion por constructor de dependencias
    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Override
    public List<ClienteDto> readAllClientes() {
        
        return clienteRepository.findAll().stream().map(
            cliente->
            new ClienteDto(cliente.getNumeroCliente(),
        cliente.getNombre(),cliente.getApellidoPaterno())
        ).toList();
    }

}
