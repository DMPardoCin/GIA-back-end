package com.example.gia.controllers;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.gia.dtos.ModeloCajaFuerteDetailDTO;
import com.example.gia.entities.ModeloCajaFuerteEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.services.ModeloCajaFuerteService;

@RestController
@RequestMapping("modelo_caja_fuerte")
public class ModeloCajaFuerteController {

    @Autowired
    private ModeloCajaFuerteService modeloCajaFuerteService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public ModeloCajaFuerteDetailDTO create(@RequestBody ModeloCajaFuerteDetailDTO dto)
            throws IllegalOperationException {
        ModeloCajaFuerteEntity entity = modeloCajaFuerteService
                .createModeloCajaFuerte(modelMapper.map(dto, ModeloCajaFuerteEntity.class));
        return modelMapper.map(entity, ModeloCajaFuerteDetailDTO.class);
    }

    @PutMapping("/{referencia}")
    @ResponseStatus(code = HttpStatus.OK)
    public ModeloCajaFuerteDetailDTO update(@PathVariable String referencia,
            @RequestBody ModeloCajaFuerteDetailDTO dto) throws EntityNotFoundException {
        ModeloCajaFuerteEntity entity = modeloCajaFuerteService
                .updateModeloCajaFuerte(referencia, modelMapper.map(dto, ModeloCajaFuerteEntity.class));
        return modelMapper.map(entity, ModeloCajaFuerteDetailDTO.class);
    }

    @DeleteMapping("/{referencia}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String referencia) throws EntityNotFoundException {
        modeloCajaFuerteService.deleteModeloCajaFuerte(referencia);
    }
}
