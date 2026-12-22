package com.innbank.innbank_api.service.implement;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.NoSuchElementException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.innbank.innbank_api.dto.DepositoDtoRequest;
import com.innbank.innbank_api.dto.DepositoDtoResponse;
import com.innbank.innbank_api.dto.MovimientoDto;
import com.innbank.innbank_api.dto.RetiroDtoRequest;
import com.innbank.innbank_api.dto.RetiroDtoResponse;
import com.innbank.innbank_api.entity.CuentaEntity;
import com.innbank.innbank_api.entity.MovimientoEntity;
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

   
    @Override
    @Transactional
    public DepositoDtoResponse depositar(Long idCuenta, DepositoDtoRequest request) {
        CuentaEntity cuenta = buscarCuenta(idCuenta); //404 si no existe

        cuenta.depositar(request.getMonto());
        MovimientoEntity mov = registrar(cuenta, "DEPOSITO", request.getMonto());
        log.info("Deposito de {} en la cuenta {}", request.getMonto(), idCuenta);
        return new DepositoDtoResponse(mov.getIdMovimiento(), idCuenta, mov.getMonto(), cuenta.getSaldo(), mov.getFecha());
    }

   
    @Override
    @Transactional
    public RetiroDtoResponse retirar(Long idCuenta, RetiroDtoRequest request) {
        CuentaEntity cuenta = buscarCuenta(idCuenta); //404 si no existe

        cuenta.retirar(request.getMonto());
        MovimientoEntity mov = registrar(cuenta, "RETIRO", request.getMonto());
        log.info("Retiro de {} de la cuenta {}", request.getMonto(), idCuenta);
        return new RetiroDtoResponse(mov.getIdMovimiento(), idCuenta, mov.getMonto(), cuenta.getSaldo(), mov.getFecha());
    }

    
    @Override
    @Transactional(readOnly = true)
    public Page<MovimientoDto> historial(Long idCuenta, LocalDate desde, LocalDate hasta, Pageable p) {
        if(desde.isAfter(hasta)){
            throw new IllegalArgumentException("La fecha desde no puede ser posterior a hasta");
        }
        if(!cuentaRepository.existsById(idCuenta)){
            throw new NoSuchElementException("No existe la cuenta " + idCuenta);
        }
        Pageable pagina = PageRequest.of(p.getPageNumber(), Math.min(p.getPageSize(), TAMANIO_MAXIMO),
                Sort.by(Sort.Direction.DESC, "fecha"));

        return movimientoRepository.findByCuenta_IdCuentaAndFechaBetween(
                idCuenta, desde.atStartOfDay(), hasta.atTime(LocalTime.MAX), pagina)
            .map(mov -> new MovimientoDto(mov.getIdMovimiento(), idCuenta, mov.getTipo(), mov.getMonto(), mov.getFecha()));
    }

    private CuentaEntity buscarCuenta(Long idCuenta) {
        return cuentaRepository.findById(idCuenta)
            .orElseThrow(() -> new NoSuchElementException("No existe la cuenta " + idCuenta));
    }

    private MovimientoEntity registrar(CuentaEntity cuenta, String tipo, BigDecimal monto) {
        return movimientoRepository.save(new MovimientoEntity(cuenta, tipo, monto, LocalDateTime.now()));
    }
}
