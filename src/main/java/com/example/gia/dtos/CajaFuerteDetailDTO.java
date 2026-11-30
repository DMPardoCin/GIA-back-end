package com.example.gia.dtos;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data 
public class CajaFuerteDetailDTO extends CajaFuerteDTO{
    public List<EmpleadoDTO> empleados=new ArrayList<>();
}
