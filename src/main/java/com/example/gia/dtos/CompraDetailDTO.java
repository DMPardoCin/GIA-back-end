package com.example.gia.dtos;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data 
public class CompraDetailDTO extends CompraDTO{
    private List<DetalleCompraDTO> detalles=new ArrayList<>();
    private List<SolicitudCompraDTO> solicitudes=new ArrayList<>();
}
