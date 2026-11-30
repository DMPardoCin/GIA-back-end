package com.example.gia.dtos;

import com.example.gia.entities.TipoHerramienta;

import lombok.Data;

@Data 
public class HerramientaDTO {
    private Long id;
    private Integer cantidad;
    private String nombre;
    private TipoHerramienta tipo;
    

}
