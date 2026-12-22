package com.innbank.innbank_api.service;

import java.util.List;

import com.innbank.innbank_api.dto.ClienteDto;
import com.innbank.innbank_api.dto.ClienteDtoRequest;

public interface IClienteService {
    List<ClienteDto> readAllClientes();
    ClienteDto readByNumero(Long numero);
    ClienteDto create(ClienteDtoRequest request);
}