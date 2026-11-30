package com.example.gia.dtos;

import java.time.LocalDate;
import java.util.List;

import lombok.Data;

@Data
public class VentaDTO {
    private Long id;
    private LocalDate fecha;
    private String observaciones;
    private ClienteDTO cliente;
    private List<CajaFuerteDTO> cajasFuertes;
}
