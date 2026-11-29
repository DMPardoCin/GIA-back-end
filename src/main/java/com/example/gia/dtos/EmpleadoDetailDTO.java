package com.example.gia.dtos;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class EmpleadoDetailDTO extends EmpleadoDTO{
    private List<PrestamoHerramientaDTO> prestamos=new ArrayList<>();
    private List<CajaFuerteDetailDTO> cajasFuertes=new ArrayList<>();

}
