package com.innbank.innbank_api.service.implement;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.innbank.innbank_api.dto.DepositoDtoRequest;
import com.innbank.innbank_api.dto.DepositoDtoResponse;
import com.innbank.innbank_api.entity.CuentaEntity;
import com.innbank.innbank_api.entity.MovimientoEntity;
import com.innbank.innbank_api.exception.RecursoNoEncontradoException;
import com.innbank.innbank_api.repository.CuentaRepository;
import com.innbank.innbank_api.repository.MovimientoRepository;
import com.innbank.innbank_api.service.IMovimientoService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MovimientoService implements IMovimientoService {
    private final CuentaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;
    private static final int TAMANIO_MAXIMO = 50;

    public MovimientoService(CuentaRepository cuentaRepository, MovimientoRepository movimientoRepository) {
        this.cuentaRepository = cuentaRepository;
        this.movimientoRepository = movimientoRepository;
    }

    //DEPOSITO: suma al saldo y registra el movimiento
    @Override
    @Transactional
    public DepositoDtoResponse depositar(Long idCuenta, DepositoDtoRequest request) {
        BigDecimal monto = validarMonto(request.getMonto());
        CuentaEntity cuenta = buscarCuenta(idCuenta); 

        cuenta.depositar(monto); 
        MovimientoEntity guardado = registrar(cuenta, "DEPOSITO", monto);
        log.info("Deposito de {} en la cuenta {}", monto, idCuenta);
        return convertirADto(cuenta, guardado);
    }

    //RETIRO: resta al saldo y registra el movimiento.
    
    @Override
    @Transactional
    public DepositoDtoResponse retirar(Long idCuenta, DepositoDtoRequest request) {
        BigDecimal monto = validarMonto(request.getMonto());
        CuentaEntity cuenta = buscarCuenta(idCuenta); //404 si no existe

        cuenta.retirar(monto); 
        MovimientoEntity guardado = registrar(cuenta, "RETIRO", monto);
        log.info("Retiro de {} de la cuenta {}", monto, idCuenta);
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

        CuentaEntity origen = buscarCuenta(request.getIdCuentaOrigen());   //404 si no existe
        CuentaEntity destino = buscarCuenta(request.getIdCuentaDestino()); //404 si no existe

        destino.depositar(monto);
        MovimientoEntity movDestino = registrar(destino, "TRANSFERENCIA", monto);

        origen.retirar(monto); //SaldoInsuficienteException -> ROLLBACK -> 409
        MovimientoEntity movOrigen = registrar(origen, "TRANSFERENCIA", monto);

        log.info("Transferencia de {} de la cuenta {} a la cuenta {}",
                monto, origen.getIdCuenta(), destino.getIdCuenta());
        return List.of(convertirADto(origen, movOrigen), convertirADto(destino, movDestino));
    }

    //HISTORIAL por paginas 
    @Override
    @Transactional(readOnly = true)
    public Page<DepositoDtoResponse> historial(Long numero, LocalDate desde, LocalDate hasta, Pageable p) {
        if(desde.isAfter(hasta)){
            throw new IllegalArgumentException("La fecha desde no puede ser posterior a hasta");
        }
        if(!cuentaRepository.existsById(numero)){
            throw new RecursoNoEncontradoException("No existe la cuenta " + numero);
        }

        Pageable pagina = PageRequest.of(p.getPageNumber(), Math.min(p.getPageSize(), TAMANIO_MAXIMO),
                Sort.by(Sort.Direction.DESC, "fecha"));

        LocalDateTime inicio = desde.atStartOfDay();
        LocalDateTime fin = hasta.atTime(LocalTime.MAX);

        return movimientoRepository.findByCuenta_IdCuentaAndFechaBetween(numero, inicio, fin, pagina).map(
            mov -> new DepositoDtoResponse(numero, null, mov.getTipo(), null,
                    mov.getIdMovimiento(), mov.getMonto(), mov.getFecha())
        );
    }

  
    private CuentaEntity buscarCuenta(Long idCuenta) {
        return cuentaRepository.findById(idCuenta)
            .orElseThrow(() -> new RecursoNoEncontradoException("No existe la cuenta " + idCuenta));
    }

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
