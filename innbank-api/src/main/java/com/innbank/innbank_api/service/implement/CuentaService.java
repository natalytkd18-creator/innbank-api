package com.innbank.innbank_api.service.implement;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.innbank.innbank_api.dto.CuentaDto;
import com.innbank.innbank_api.dto.CuentaDtoRequest;
import com.innbank.innbank_api.entity.ClienteEntity;
import com.innbank.innbank_api.entity.CuentaEntity;
import com.innbank.innbank_api.repository.ClienteRepository;
import com.innbank.innbank_api.repository.CuentaRepository;

@Service
public class CuentaService {

    private final ClienteRepository clienteRepository;
    private final CuentaRepository cuentaRepository;

    public CuentaService(ClienteRepository clienteRepository, CuentaRepository cuentaRepository) {
        this.clienteRepository = clienteRepository;
        this.cuentaRepository = cuentaRepository;
    }

 
    @Transactional(readOnly = true)
    public List<CuentaDto> readCuentas(Long numero) {
        if(!clienteRepository.existsById(numero)){
            throw new NoSuchElementException("No existe el cliente " + numero);
        }
        return cuentaRepository.findByCliente_IdCliente(numero).stream()
            .map(cuenta -> convertirADto(cuenta, numero)).toList();
    }

    
    @Transactional
    public CuentaDto abrirCuenta(Long numero, CuentaDtoRequest request) {
        ClienteEntity cliente = clienteRepository.findById(numero)
            .orElseThrow(() -> new NoSuchElementException("No existe el cliente " + numero));

        CuentaEntity nueva = new CuentaEntity(cliente, request.getTipo().trim().toUpperCase(), BigDecimal.ZERO);
        return convertirADto(cuentaRepository.save(nueva), numero);
    }

    private CuentaDto convertirADto(CuentaEntity cuenta, Long numero) {
        return new CuentaDto(cuenta.getIdCuenta(), numero, cuenta.getTipo(), cuenta.getSaldo());
    }
}
