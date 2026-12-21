package com.innbank.innbank_api.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import com.innbank.innbank_api.exception.SaldoInsuficienteException;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name="cuenta")
public class CuentaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id_cuenta")
    private Long idCuenta;

    //Muchas cuentas pertenecen a un cliente.
   
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="id_cliente")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private ClienteEntity cliente;

    @Column(name="tipo")
    private String tipo; 

    @Column(name="saldo")
    private BigDecimal saldo; 


    public CuentaEntity(ClienteEntity cliente, String tipo, BigDecimal saldo) {
        this.cliente = cliente;
        this.tipo = tipo;
        this.saldo = saldo;
    }

    //Sumar el monto al saldo
    public void depositar(BigDecimal monto) {
        this.saldo = this.saldo.add(monto);
    }

    //Resta el monto al saldo
    public void retirar(BigDecimal monto) {
        if (this.saldo.compareTo(monto) < 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente en la cuenta " + this.idCuenta);
        }
        this.saldo = this.saldo.subtract(monto);
    }
}