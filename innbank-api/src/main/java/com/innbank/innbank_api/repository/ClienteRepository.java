package com.innbank.innbank_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.innbank.innbank_api.entity.ClienteEntity;

public interface ClienteRepository extends JpaRepository<ClienteEntity, Long> {
    // Aquí puedes definir métodos de consulta personalizados si es necesario

}
