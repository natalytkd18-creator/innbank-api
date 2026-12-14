package com.innbank.innbank_api.service;

import java.util.List;

import com.innbank.innbank_api.dto.DepositoDtoRequest;
import com.innbank.innbank_api.dto.DepositoDtoResponse;


public interface IMovimientoService {
    public DepositoDtoResponse depositar(Long idCuenta, DepositoDtoRequest request); 
    public DepositoDtoResponse retirar(Long idCuenta, DepositoDtoRequest request);   
    public List<DepositoDtoResponse> transferir(DepositoDtoRequest request);          
}
