package com.innbank.innbank_api.repository;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.innbank.innbank_api.entity.MovimientoEntity;

public interface MovimientoRepository extends JpaRepository<MovimientoEntity, Long> {
Page<MovimientoEntity> findByCuenta_IdCuentaAndFechaBetween(
        Long idCuenta, LocalDateTime desde, LocalDateTime hasta, Pageable p);
}
