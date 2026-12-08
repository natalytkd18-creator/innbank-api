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
    @Column(name="id_cliente")
    private Long idCliente;
    @Column(name="nombre")
    private String nombre;
    @Column (name="apellido_paterno")
    private String apellidoPaterno;
    @Column (name="apellido_materno")
    private String apellidoMaterno;
    @Column (name="telefono")
    private String telefono;
    @Column (name="correo")
    private String correo;
    @Column (name="pin")
    private String pin;
    public ClienteEntity(Long idCliente, String nombre, String apellidoPaterno, String apellidoMaterno,
            String telefono, String correo, String pin) {
        this.idCliente = idCliente;
        this.nombre = nombre;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.telefono = telefono;
        this.correo = correo;
        this.pin = pin;
    }

    public ClienteEntity() {
    }
    public Long getIdCliente() {
        return idCliente;
    }
    public void setIdCliente(Long idCliente) {
        this.idCliente = idCliente;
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
    public String getTelefono() {
        return telefono;
    }
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
    public String getCorreo() {
        return correo;
    }
    public void setCorreo(String correo) {
        this.correo = correo;
    }
    public String getPin() {
        return pin;
    }
    public void setPin(String pin) {
        this.pin = pin;
    }

    
}
