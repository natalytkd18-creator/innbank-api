package com.innbank.innbank_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="cliente")
public class ClienteEntity {
    @Id //Indicar que el atributo es la llave primaria
    //Como es autoincrement
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    //Indica  a que columna se refiere
    @Column(name="numero_cliente")
    private Long numeroCliente;
    @Column(name="nombre")
    private String nombre;
    @Column (name="apellido_paterno")
    private String apellidoPaterno;
    @Column (name="apellido_materno")
    private String apellidoMaterno;
    @Column (name="pin")
    private String pin;
    public ClienteEntity(Long numeroCliente, String nombre, String apellidoPaterno, String apellidoMaterno,
            String pin) {
        this.numeroCliente = numeroCliente;
        this.nombre = nombre;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.pin = pin;
    }

    public ClienteEntity() {
    }
    public Long getNumeroCliente() {
        return numeroCliente;
    }
    public void setNumeroCliente(Long numeroCliente) {
        this.numeroCliente = numeroCliente;
    }
    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public String getApellidoPaterno() {
        return apellidoPaterno;
    }
    public void setApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = apellidoPaterno;
    }
    public String getApellidoMaterno() {
        return apellidoMaterno;
    }
    public void setApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = apellidoMaterno;
    }
    public String getPin() {
        return pin;
    }
    public void setPin(String pin) {
        this.pin = pin;
    }

    
}
