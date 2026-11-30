package com.example.gia.dtos;

import lombok.Data;

@Data 
public class ListaHerramientaDTO {
    private Long id;
    private ModeloCajaFuerteDTO modelo;
    private Double cantidad;
    private HerramientaDTO herramienta;
    
}
