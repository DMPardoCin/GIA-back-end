package com.example.gia.dtos;

import com.example.gia.entities.TipoArticulo;

import lombok.Data;

@Data 
public class DetalleSolicitudCompraDTO {
    private String nombreArticulo;
    private Double cantidad;
    private TipoArticulo tipo;
    private SolicitudCompraDTO solicitud;
    
}
