package com.example.gia.dtos;

import java.time.LocalDate;

import com.example.gia.entities.EstadoSolicitudCompra;

import lombok.Data;

@Data
public class SolicitudCompraDTO {

    private Long id;
    private LocalDate fecha;
    private EstadoSolicitudCompra estado;
    
}
