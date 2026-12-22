package com.innbank.innbank_api.service.implement;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.innbank.innbank_api.dto.TransferenciaDtoRequest;
import com.innbank.innbank_api.dto.TransferenciaDtoResponse;
import com.innbank.innbank_api.entity.CuentaEntity;
import com.innbank.innbank_api.entity.MovimientoEntity;
import com.innbank.innbank_api.repository.CuentaRepository;
import com.innbank.innbank_api.repository.MovimientoRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TransferenciaService {

    private final CuentaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;

    public TransferenciaService(CuentaRepository cuentaRepository, MovimientoRepository movimientoRepository) {
        this.cuentaRepository = cuentaRepository;
        this.movimientoRepository = movimientoRepository;
    }


    @Transactional
    public TransferenciaDtoResponse transferir(TransferenciaDtoRequest request) {
        if(request.getIdCuentaOrigen().equals(request.getIdCuentaDestino())){
            throw new IllegalArgumentException("La cuenta origen y destino no pueden ser la misma"); //400
        }

        CuentaEntity origen = buscarCuenta(request.getIdCuentaOrigen());   
        CuentaEntity destino = buscarCuenta(request.getIdCuentaDestino()); 
        BigDecimal monto = request.getMonto();

        origen.retirar(monto);   
        destino.depositar(monto);

        LocalDateTime ahora = LocalDateTime.now();
        movimientoRepository.save(new MovimientoEntity(origen, "TRANSFERENCIA", monto, ahora));
        movimientoRepository.save(new MovimientoEntity(destino, "TRANSFERENCIA", monto, ahora));

        log.info("Transferencia de {} de la cuenta {} a la cuenta {}", monto, origen.getIdCuenta(), destino.getIdCuenta());
        return new TransferenciaDtoResponse(origen.getIdCuenta(), origen.getSaldo(),
                destino.getIdCuenta(), destino.getSaldo(), monto, ahora);
    }

    private CuentaEntity buscarCuenta(Long idCuenta) {
        return cuentaRepository.findById(idCuenta)
            .orElseThrow(() -> new NoSuchElementException("No existe la cuenta " + idCuenta));
    }
}
