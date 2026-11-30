package com.example.gia.dtos;

import java.time.LocalDate;

import lombok.Data;

@Data 
public class CompraDTO {
    private Long id;
    private String observaciones;
    private LocalDate fecha;
    private ProveedorDTO proveedor;
    
}
