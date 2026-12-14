package com.innbank.innbank_api.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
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
@Table(name="cliente")
public class ClienteEntity {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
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

    //Un cliente, muchas cuentas.
    @OneToMany(mappedBy = "cliente")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<CuentaEntity> cuentas = new ArrayList<>();

    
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
}