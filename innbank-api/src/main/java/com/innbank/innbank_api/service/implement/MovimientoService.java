package com.innbank.innbank_api.service.implement;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.innbank.innbank_api.dto.DepositoDtoRequest;
import com.innbank.innbank_api.dto.DepositoDtoResponse;
import com.innbank.innbank_api.entity.CuentaEntity;
import com.innbank.innbank_api.entity.MovimientoEntity;
import com.innbank.innbank_api.repository.CuentaRepository;
import com.innbank.innbank_api.repository.MovimientoRepository;
import com.innbank.innbank_api.service.IMovimientoService;

@Service
public class MovimientoService implements IMovimientoService {
    private final CuentaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;

    public MovimientoService(CuentaRepository cuentaRepository, MovimientoRepository movimientoRepository) {
        this.cuentaRepository = cuentaRepository;
        this.movimientoRepository = movimientoRepository;
    }

    
    @Override
    @Transactional
    public DepositoDtoResponse depositar(Long idCuenta, DepositoDtoRequest request) {
        BigDecimal monto = request.getMonto();

        // El monto debe ser mayor a 0
        if(monto == null || monto.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("El monto debe ser mayor a 0");
        }
       
        Optional<CuentaEntity> cuentaEncontrada = cuentaRepository.findById(idCuenta);
        if(cuentaEncontrada.isEmpty()){
            return null;
        }
        CuentaEntity cuenta = cuentaEncontrada.get();

        //Sumar al saldo 
        cuenta.depositar(monto);

        // Registra el movimiento con la fecha de ahora
        MovimientoEntity movimiento = new MovimientoEntity(cuenta, "DEPOSITO", monto, LocalDateTime.now());
        MovimientoEntity guardado = movimientoRepository.save(movimiento);

        return new DepositoDtoResponse(cuenta.getIdCuenta(), cuenta.getCliente().getIdCliente(),
                cuenta.getTipo(), cuenta.getSaldo(), guardado.getIdMovimiento(), monto, guardado.getFecha());
    }
}
