package com.innbank.innbank_api.dto;
//data transfer object y sirve para transferir datos entre 
// capas de la aplicación, por ejemplo entre la capa de presentación
//  y la capa de negocio. Se utiliza para mostrar los datos de manera
//no comprometedora
public class ClienteDto {
private Long numeroCliente;
private String nombre;  
private String apellidoPaterno;
public ClienteDto(Long numeroCliente, String nombre, String apellidoPaterno) {
    this.numeroCliente = numeroCliente;
    this.nombre = nombre;
    this.apellidoPaterno = apellidoPaterno;
}
public ClienteDto() {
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




}
