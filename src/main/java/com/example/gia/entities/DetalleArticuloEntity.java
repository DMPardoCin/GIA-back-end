package com.example.gia.entities;

import jakarta.persistence.MappedSuperclass;
import lombok.Data;

@MappedSuperclass 
@Data
public class DetalleArticuloEntity extends BaseEntity{
    private String nombreArticulo;
    private Double cantidad;
    private TipoArticulo tipo;

}
