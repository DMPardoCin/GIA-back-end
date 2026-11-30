package com.example.gia.controllers;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.gia.dtos.CajaFuerteDTO;
import com.example.gia.dtos.CajaFuerteDetailDTO;
import com.example.gia.entities.CajaFuerteEntity;
import com.example.gia.entities.EstadoCajaFuerte;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.services.CajaFuerteService;

@RestController
@RequestMapping("caja_fuerte")
public class CajaFuerteController {

    @Autowired
    private CajaFuerteService cajaFuerteService;

    @Autowired
    private ModelMapper modelMapper;

    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    public List<CajaFuerteDetailDTO> findAll() throws EntityNotFoundException {
        List<CajaFuerteEntity> cajasFuertes = cajaFuerteService.getAll();
        return cajasFuertes.stream().map(this::toCajaFuerteDTO).collect(Collectors.toList());
    }

    @GetMapping("/buscar")
    @ResponseStatus(code = HttpStatus.OK)
    public List<CajaFuerteDetailDTO> buscar(// parametros
            @RequestParam(required = false) EstadoCajaFuerte estado,
            @RequestParam(required = false) String serial,
            @RequestParam(required = false) String referencia,
            @RequestParam(required = false) String encargado) {
        return cajaFuerteService.buscar(estado, serial, referencia, encargado)
                .stream()
                .map(this::toCajaFuerteDTO)
                .collect(Collectors.toList());
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public CajaFuerteDetailDTO create(@RequestBody CajaFuerteDTO cajaFuerte)
            throws IllegalOperationException, EntityNotFoundException {
        CajaFuerteEntity cajaFuerteEntity = cajaFuerteService
                .createCajaFuerte(modelMapper.map(cajaFuerte, CajaFuerteEntity.class));
        return modelMapper.map(cajaFuerteEntity, CajaFuerteDetailDTO.class);
    }

    @PutMapping("/{serial}")
    @ResponseStatus(code = HttpStatus.OK)
    public CajaFuerteDTO update(@PathVariable String serial,
            @RequestBody CajaFuerteDetailDTO dto)
            throws EntityNotFoundException, IllegalOperationException {
        CajaFuerteEntity actualizada = cajaFuerteService.updateCajaFuerte(serial, modelMapper.map(dto, CajaFuerteEntity.class));
        return modelMapper.map(actualizada, CajaFuerteDTO.class);
    }

    @DeleteMapping(value = "/{serial}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String serial)throws EntityNotFoundException, IllegalOperationException {
        cajaFuerteService.deleteCajaFuerte(serial);
    }


    private CajaFuerteDetailDTO toCajaFuerteDTO(CajaFuerteEntity entity) {
        return modelMapper.map(entity, CajaFuerteDetailDTO.class);
    }

}
