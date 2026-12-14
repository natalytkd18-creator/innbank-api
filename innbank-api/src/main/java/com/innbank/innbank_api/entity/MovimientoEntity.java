package com.innbank.innbank_api.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name="movimiento")
public class MovimientoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id_movimiento")
    private Long idMovimiento;

    //Muchos movimientos pertenecen a una cuenta
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="id_cuenta")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private CuentaEntity cuenta;

    @Column(name="tipo")
    private String tipo; 

    @Column(name="monto")
    private BigDecimal monto;

    @Column(name="fecha")
    private LocalDateTime fecha; 

    //Registrar un movimiento
    public MovimientoEntity(CuentaEntity cuenta, String tipo, BigDecimal monto, LocalDateTime fecha) {
        this.cuenta = cuenta;
        this.tipo = tipo;
        this.monto = monto;
        this.fecha = fecha;
    }
}