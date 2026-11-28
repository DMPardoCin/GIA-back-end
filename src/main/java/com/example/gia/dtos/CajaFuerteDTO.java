package com.example.gia.dtos;

import com.example.gia.entities.EstadoCajaFuerte;

import lombok.Data;

@Data 
public class CajaFuerteDTO {
    private String serial;
    private Double precio;
    private EstadoCajaFuerte estadoCajaFuerte;
    private String obervaciones;
    private ModeloCajaFuerteDTO modelo;

}
