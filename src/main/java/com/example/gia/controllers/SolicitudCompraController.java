package com.example.gia.controllers;

import java.time.LocalDate;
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

import com.example.gia.dtos.SolicitudCompraDetailDTO;
import com.example.gia.entities.EstadoSolicitudCompra;
import com.example.gia.entities.SolicitudCompraEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.services.SolicitudCompraService;

@RestController
@RequestMapping("solicitud_compra")
public class SolicitudCompraController {

    @Autowired
    private SolicitudCompraService solicitudCompraService;

    @Autowired
    private ModelMapper modelMapper;

    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    public List<SolicitudCompraDetailDTO> buscar(@RequestParam(required = false) LocalDate fecha) {
        return solicitudCompraService.buscar(fecha).stream()
                .map(this::toSolicitudCompraDetailDTO)
                .collect(Collectors.toList());
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public SolicitudCompraDetailDTO create(@RequestBody SolicitudCompraDetailDTO dto)
            throws IllegalOperationException {
        SolicitudCompraEntity entity = solicitudCompraService
                .createSolicitudCompra(modelMapper.map(dto, SolicitudCompraEntity.class));
        return toSolicitudCompraDetailDTO(entity);
    }

    @PutMapping("/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public SolicitudCompraDetailDTO update(@PathVariable Long id, @RequestBody SolicitudCompraDetailDTO dto)
            throws EntityNotFoundException {
        SolicitudCompraEntity entity = solicitudCompraService
                .updateSolicitudCompra(id, modelMapper.map(dto, SolicitudCompraEntity.class));
        return toSolicitudCompraDetailDTO(entity);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException {
        solicitudCompraService.deleteSolicitudCompra(id);
    }

    private SolicitudCompraDetailDTO toSolicitudCompraDetailDTO(SolicitudCompraEntity entity) {
        return modelMapper.map(entity, SolicitudCompraDetailDTO.class);
    }

    @GetMapping("/buscar")
    public List<SolicitudCompraDetailDTO> buscar(
            @RequestParam(required = false) EstadoSolicitudCompra estado,
            @RequestParam(required = false) String articulo) {
        return solicitudCompraService.buscar(estado, articulo).stream()
                .map(this::toSolicitudCompraDetailDTO)
                .collect(Collectors.toList());
    }
}
