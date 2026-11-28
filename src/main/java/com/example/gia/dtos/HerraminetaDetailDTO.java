package com.example.gia.dtos;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data 
public class HerraminetaDetailDTO extends HerramientaDTO{
    private List<PrestamoHerramientaDTO> prestamos=new ArrayList<>();
}
