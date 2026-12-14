package com.innbank.innbank_api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.innbank.innbank_api.entity.CuentaEntity;

public interface CuentaRepository extends JpaRepository<CuentaEntity, Long> {

    
    List<CuentaEntity> findByCliente_IdCliente(Long idCliente);
}