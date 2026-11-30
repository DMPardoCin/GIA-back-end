package com.example.gia.dtos;

import java.time.LocalDate;

import lombok.Data;

@Data 
public class PrestamoHerramientaDTO {
    private Long id;
    private LocalDate fechaPrestamo;
    private LocalDate fechaDevolucion;
    private String observaciones;
    private EmpleadoDTO empleado;
    private HerramientaDTO herramienta;
}
