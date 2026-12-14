package com.innbank.innbank_api.service;

import com.innbank.innbank_api.dto.DepositoDtoRequest;
import com.innbank.innbank_api.dto.DepositoDtoResponse;

public interface IMovimientoService {
    public DepositoDtoResponse depositar(Long idCuenta, DepositoDtoRequest request); 
}
