package com.innbank.innbank_api.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.innbank.innbank_api.dto.DepositoDtoRequest;
import com.innbank.innbank_api.dto.DepositoDtoResponse;
import com.innbank.innbank_api.dto.MovimientoDto;
import com.innbank.innbank_api.dto.RetiroDtoRequest;
import com.innbank.innbank_api.dto.RetiroDtoResponse;

public interface IMovimientoService {
    DepositoDtoResponse depositar(Long idCuenta, DepositoDtoRequest request);
    RetiroDtoResponse retirar(Long idCuenta, RetiroDtoRequest request);
    Page<MovimientoDto> historial(Long idCuenta, LocalDate desde, LocalDate hasta, Pageable p);
}
