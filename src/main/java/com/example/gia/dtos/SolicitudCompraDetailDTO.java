package com.example.gia.dtos;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data 
public class SolicitudCompraDetailDTO extends SolicitudCompraDTO{
    private List<DetalleSolicitudCompraDTO>detalles=new ArrayList<>();

}
