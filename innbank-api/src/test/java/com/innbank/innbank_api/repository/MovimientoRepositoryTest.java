package com.innbank.innbank_api.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.innbank.innbank_api.entity.ClienteEntity;
import com.innbank.innbank_api.entity.CuentaEntity;
import com.innbank.innbank_api.entity.MovimientoEntity;


@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
class MovimientoRepositoryTest {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private CuentaRepository cuentaRepository;

    @Autowired
    private MovimientoRepository movimientoRepository;

    private Long idCuenta;

    private static final LocalDate DESDE = LocalDate.of(2026, 12, 1);
    private static final LocalDate HASTA = LocalDate.of(2026, 12, 31);

    
    private Page<MovimientoEntity> buscar(Long cuenta, LocalDate desde, LocalDate hasta, int size) {
        Pageable pagina = PageRequest.of(0, size, Sort.by(Sort.Direction.DESC, "fecha"));
        return movimientoRepository.findByCuenta_IdCuentaAndFechaBetween(
                cuenta, desde.atStartOfDay(), hasta.atTime(LocalTime.MAX), pagina);
    }

    @BeforeEach
    void setUp() {
        ClienteEntity cliente = clienteRepository.save(
                new ClienteEntity(null, "Ana", "Lopez", "Ruiz", "5512345678", "ana@correo.com", "1234"));
        CuentaEntity cuenta = cuentaRepository.save(new CuentaEntity(cliente, "AHORRO", new BigDecimal("1000")));
        CuentaEntity otra = cuentaRepository.save(new CuentaEntity(cliente, "CORRIENTE", new BigDecimal("500")));
        idCuenta = cuenta.getIdCuenta();

        
        guardar(cuenta, "DEPOSITO", "100", LocalDateTime.of(2026, 12, 1, 0, 0));      
        guardar(cuenta, "RETIRO", "50", LocalDateTime.of(2026, 12, 15, 12, 30));
        guardar(cuenta, "TRANSFERENCIA", "20", LocalDateTime.of(2026, 12, 31, 23, 59)); 

        
        guardar(cuenta, "DEPOSITO", "10", LocalDateTime.of(2026, 11, 30, 23, 59));
        guardar(cuenta, "DEPOSITO", "10", LocalDateTime.of(2027, 1, 1, 0, 0));

      
        guardar(otra, "DEPOSITO", "999", LocalDateTime.of(2026, 12, 10, 10, 0));
    }

    private void guardar(CuentaEntity cuenta, String tipo, String monto, LocalDateTime fecha) {
        movimientoRepository.save(new MovimientoEntity(cuenta, tipo, new BigDecimal(monto), fecha));
    }

    @Test
    @DisplayName("Solo regresa los movimientos de la cuenta dentro del rango de fechas")
    void filtraPorCuentaYFechas() {
        Page<MovimientoEntity> resultado = buscar(idCuenta, DESDE, HASTA, 10);

        assertEquals(3, resultado.getTotalElements());
        assertTrue(resultado.getContent().stream()
                .allMatch(m -> m.getCuenta().getIdCuenta().equals(idCuenta)));
    }

    @Test
    @DisplayName("Ordena del movimiento mas reciente al mas antiguo")
    void ordenDescendente() {
        Page<MovimientoEntity> resultado = buscar(idCuenta, DESDE, HASTA, 10);

        assertEquals(LocalDateTime.of(2026, 12, 31, 23, 59), resultado.getContent().get(0).getFecha());
        assertEquals(LocalDateTime.of(2026, 12, 1, 0, 0), resultado.getContent().get(2).getFecha());
    }

    @Test
    @DisplayName("Pagina los resultados")
    void paginacion() {
        Page<MovimientoEntity> resultado = buscar(idCuenta, DESDE, HASTA, 2);

        assertEquals(2, resultado.getContent().size());
        assertEquals(3, resultado.getTotalElements());
        assertEquals(2, resultado.getTotalPages());
    }

    @Test
    @DisplayName("Sin movimientos en el rango regresa una pagina vacia")
    void rangoSinMovimientos() {
        Page<MovimientoEntity> resultado = buscar(idCuenta, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31), 10);

        assertTrue(resultado.isEmpty());
    }
}
