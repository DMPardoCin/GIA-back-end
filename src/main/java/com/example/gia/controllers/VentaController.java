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

import com.example.gia.dtos.VentaDTO;
import com.example.gia.dtos.VentaDetailDTO;
import com.example.gia.entities.VentaEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.services.VentaService;

@RestController
@RequestMapping("venta")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @Autowired
    private ModelMapper modelMapper;

    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    public List<VentaDTO> findAll() throws EntityNotFoundException {
        return ventaService.getAll().stream()
                .map(this::toVentaDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/fecha")
    @ResponseStatus(code = HttpStatus.OK)
    public List<VentaDTO> getByFecha(@RequestParam LocalDate fecha) throws EntityNotFoundException {
        return ventaService.getByFecha(fecha).stream()
                .map(this::toVentaDTO)
                .collect(Collectors.toList());
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public VentaDTO create(@RequestBody VentaDetailDTO dto)
            throws IllegalOperationException, EntityNotFoundException {
        VentaEntity entity = ventaService.createVenta(toVentaEntity(dto));
        return toVentaDTO(entity);
    }

    @PutMapping("/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public VentaDTO update(@PathVariable Long id, @RequestBody VentaDetailDTO dto)
            throws EntityNotFoundException, IllegalOperationException {
        VentaEntity entity = ventaService.updateVenta(id, toVentaEntity(dto));
        return toVentaDTO(entity);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException {
        ventaService.deleteVenta(id);
    }

    @GetMapping("/buscar")
    @ResponseStatus(code = HttpStatus.OK)
    public List<VentaDTO> buscar(
            @RequestParam(required = false) String cliente,
            @RequestParam(required = false) String serial) {
        return ventaService.buscar(cliente, serial).stream()
                .map(this::toVentaDTO)
                .collect(Collectors.toList());
    }

    private VentaEntity toVentaEntity(VentaDTO dto) {
        return modelMapper.map(dto, VentaEntity.class);
    }

    private VentaDTO toVentaDTO(VentaEntity entity) {
        return modelMapper.map(entity, VentaDTO.class);
    }
}
