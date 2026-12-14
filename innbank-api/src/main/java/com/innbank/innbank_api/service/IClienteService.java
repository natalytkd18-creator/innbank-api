package com.innbank.innbank_api.service;

import java.util.List;

import com.innbank.innbank_api.dto.ClienteDto;
import com.innbank.innbank_api.dto.ClienteDtoRequest;
import com.innbank.innbank_api.dto.DepositoDtoRequest;
import com.innbank.innbank_api.dto.DepositoDtoResponse;

public interface IClienteService {
    public List<ClienteDto> readAllClientes();
    public ClienteDto readByNumero(Long numero); 
    public ClienteDto create(ClienteDtoRequest cliente);

    //cuentas de un cliente
    public List<DepositoDtoResponse> readCuentas(Long numero); 
    public DepositoDtoResponse abrirCuenta(Long numero, DepositoDtoRequest request); 
}
