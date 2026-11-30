package com.example.gia.dtos;

import com.example.gia.entities.TipoMaterial;

import lombok.Data;

@Data 
public class MaterialDTO {
    private Long id;
    private Integer cantidad;
    private String nombre;
    private TipoMaterial tipo;
    
}
