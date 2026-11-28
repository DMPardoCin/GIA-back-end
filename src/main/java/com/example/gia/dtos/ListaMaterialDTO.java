package com.example.gia.dtos;

import lombok.Data;

@Data 
public class ListaMaterialDTO {
    private ModeloCajaFuerteDTO modelo;
    private Double cantidad;
    private MaterialDTO material;
}
