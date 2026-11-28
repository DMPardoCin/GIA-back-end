package com.example.gia.controllers;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.gia.entities.CajaFuerteEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.services.CajaFuerteService;


@RestController
@RequestMapping("caja_fuerte")
public class CajaFuerteController {

    @Autowired 
    private CajaFuerteService cajaFuerteService;
    
    //@Autowired 
    //private ModelMapper modelMapper;

    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    public List<CajaFuerteEntity> findAll()throws EntityNotFoundException{
        List<CajaFuerteEntity> cajasFuertes=cajaFuerteService.getAll();
        return cajasFuertes;
    }




}
