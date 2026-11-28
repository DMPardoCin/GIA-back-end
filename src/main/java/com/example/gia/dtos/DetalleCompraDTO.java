package com.example.gia.dtos;

import com.example.gia.entities.TipoArticulo;

import lombok.Data;

@Data 
public class DetalleCompraDTO {
    private Double precio;
    private Double cantidad;
    private TipoArticulo tipo;
    private String nombreArticulo;
    private ProveedorDTO proveedor;
    private CompraDTO compra;
}
