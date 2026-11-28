package com.example.gia.dtos;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data 
public class ModeloCajaFuerteDetailDTO extends ModeloCajaFuerteDTO{
    private List<CajaFuerteDTO> cajasFuertes=new ArrayList<>();
}
