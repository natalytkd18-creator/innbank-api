package com.innbank.innbank_api.service.implement;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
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

    //DEPOSITO: suma al saldo y registra el movimiento
    @Override
    @Transactional
    public DepositoDtoResponse depositar(Long idCuenta, DepositoDtoRequest request) {
        BigDecimal monto = validarMonto(request.getMonto());

        Optional<CuentaEntity> cuentaEncontrada = cuentaRepository.findById(idCuenta);
        if(cuentaEncontrada.isEmpty()){
            return null; //404
        }
        CuentaEntity cuenta = cuentaEncontrada.get();

        cuenta.depositar(monto); //saldo.add(monto)
        MovimientoEntity guardado = registrar(cuenta, "DEPOSITO", monto);
        return convertirADto(cuenta, guardado);
    }

    //RETIRO: resta al saldo y registra el movimiento.
    
    @Override
    @Transactional
    public DepositoDtoResponse retirar(Long idCuenta, DepositoDtoRequest request) {
        BigDecimal monto = validarMonto(request.getMonto());

        Optional<CuentaEntity> cuentaEncontrada = cuentaRepository.findById(idCuenta);
        if(cuentaEncontrada.isEmpty()){
            return null; //404
        }
        CuentaEntity cuenta = cuentaEncontrada.get();

        cuenta.retirar(monto); 
        MovimientoEntity guardado = registrar(cuenta, "RETIRO", monto);
        return convertirADto(cuenta, guardado);
    }

    //TRANSFERENCIA: retira de una cuenta y deposita en otra, todo o nada.
 
    @Override
    @Transactional
    public List<DepositoDtoResponse> transferir(DepositoDtoRequest request) {
        BigDecimal monto = validarMonto(request.getMonto());
        if(request.getIdCuentaOrigen() == null || request.getIdCuentaDestino() == null){
            throw new IllegalArgumentException("Indica idCuentaOrigen e idCuentaDestino");
        }
        if(request.getIdCuentaOrigen().equals(request.getIdCuentaDestino())){
            throw new IllegalArgumentException("La cuenta origen y destino no pueden ser la misma");
        }

        Optional<CuentaEntity> origenEncontrada = cuentaRepository.findById(request.getIdCuentaOrigen());
        Optional<CuentaEntity> destinoEncontrada = cuentaRepository.findById(request.getIdCuentaDestino());
        if(origenEncontrada.isEmpty() || destinoEncontrada.isEmpty()){
            return null; //404
        }
        CuentaEntity origen = origenEncontrada.get();
        CuentaEntity destino = destinoEncontrada.get();

        
        destino.depositar(monto);
        MovimientoEntity movDestino = registrar(destino, "TRANSFERENCIA", monto);

        
        origen.retirar(monto);
        MovimientoEntity movOrigen = registrar(origen, "TRANSFERENCIA", monto);

        return List.of(convertirADto(origen, movOrigen), convertirADto(destino, movDestino));
    }

    //El monto debe ser mayor a 0
    private BigDecimal validarMonto(BigDecimal monto) {
        if(monto == null || monto.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("El monto debe ser mayor a 0");
        }
        return monto;
    }

    
    private MovimientoEntity registrar(CuentaEntity cuenta, String tipo, BigDecimal monto) {
        MovimientoEntity movimiento = new MovimientoEntity(cuenta, tipo, monto, LocalDateTime.now());
        return movimientoRepository.save(movimiento);
    }

    private DepositoDtoResponse convertirADto(CuentaEntity cuenta, MovimientoEntity movimiento) {
        return new DepositoDtoResponse(cuenta.getIdCuenta(), cuenta.getCliente().getIdCliente(),
                cuenta.getTipo(), cuenta.getSaldo(), movimiento.getIdMovimiento(), movimiento.getMonto(),
                movimiento.getFecha());
    }
}
