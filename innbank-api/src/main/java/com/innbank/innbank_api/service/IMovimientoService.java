package com.innbank.innbank_api.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.innbank.innbank_api.dto.DepositoDtoRequest;
import com.innbank.innbank_api.dto.DepositoDtoResponse;


public interface IMovimientoService {
    public DepositoDtoResponse depositar(Long idCuenta, DepositoDtoRequest request); 
    public DepositoDtoResponse retirar(Long idCuenta, DepositoDtoRequest request);   
    public List<DepositoDtoResponse> transferir(DepositoDtoRequest request); 
     public Page<DepositoDtoResponse> historial(Long numero, LocalDate desde, LocalDate hasta, Pageable p);
}         

