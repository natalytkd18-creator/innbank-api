package com.innbank.innbank_api.service.implement;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.innbank.innbank_api.client.TipoCambioClient;
import com.innbank.innbank_api.dto.SaldoConvertidoDto;
import com.innbank.innbank_api.dto.TipoCambio;
import com.innbank.innbank_api.entity.CuentaEntity;
import com.innbank.innbank_api.repository.CuentaRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TipoCambioService {

    private static final String MONEDA_BASE = "MXN";

    private final CuentaRepository cuentaRepository;
    private final TipoCambioClient tipoCambioClient; //se inyecta como cualquier bean

    public TipoCambioService(CuentaRepository cuentaRepository, TipoCambioClient tipoCambioClient) {
        this.cuentaRepository = cuentaRepository;
        this.tipoCambioClient = tipoCambioClient;
    }

    //Saldo de la cuenta (en MXN) convertido a otra moneda con el tipo de cambio de MockAPI
    @Transactional(readOnly = true)
    public SaldoConvertidoDto saldoEn(Long idCuenta, String moneda) {
        CuentaEntity cuenta = cuentaRepository.findById(idCuenta)
            .orElseThrow(() -> new NoSuchElementException("No existe la cuenta " + idCuenta)); //404

        String destino = moneda.trim().toUpperCase();
        BigDecimal tipoCambio = tipoCambio(destino);
        BigDecimal convertido = cuenta.getSaldo().multiply(tipoCambio).setScale(2, RoundingMode.HALF_EVEN);

        log.info("Saldo de la cuenta {} convertido a {} con tipo de cambio {}", idCuenta, destino, tipoCambio);
        return new SaldoConvertidoDto(idCuenta, cuenta.getSaldo(), destino, tipoCambio, convertido);
    }

    //Consulta MockAPI: cuanto vale 1 MXN en la moneda pedida
    private BigDecimal tipoCambio(String moneda) {
        if (MONEDA_BASE.equals(moneda)) {
            return BigDecimal.ONE;
        }
        List<TipoCambio> respuesta = tipoCambioClient.ultimo(MONEDA_BASE);
        if (respuesta == null || respuesta.isEmpty() || respuesta.get(0).rates() == null) {
            throw new NoSuchElementException("No hay tipo de cambio para " + MONEDA_BASE + " en MockAPI"); //404
        }
        BigDecimal valor = respuesta.get(0).rates().get(moneda);
        if (valor == null) {
            throw new IllegalArgumentException("Moneda no soportada: " + moneda); //400
        }
        return valor;
    }
}
