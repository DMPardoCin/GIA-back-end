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

import com.example.gia.dtos.CompraDTO;
import com.example.gia.dtos.CompraDetailDTO;
import com.example.gia.entities.CompraEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.services.CompraService;

@RestController
@RequestMapping("compra")
public class CompraController {

    @Autowired
    private CompraService compraService;

    @Autowired
    private ModelMapper modelMapper;

    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    public List<CompraDetailDTO> findAll() throws EntityNotFoundException {
        return compraService.getAll().stream()
                .map(this::toCompraDetailDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/fecha")
    @ResponseStatus(code = HttpStatus.OK)
    public List<CompraDetailDTO> getByFecha(@RequestParam LocalDate fecha) throws EntityNotFoundException {
        return compraService.getByFecha(fecha).stream()
                .map(this::toCompraDetailDTO)
                .collect(Collectors.toList());
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public CompraDetailDTO create(@RequestBody CompraDetailDTO dto)
            throws IllegalOperationException {
        CompraEntity entity = compraService.createCompra(toCompraEntity(dto));
        return toCompraDetailDTO(entity);
    }

    @PutMapping("/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public CompraDetailDTO update(@PathVariable Long id, @RequestBody CompraDTO dto)
            throws EntityNotFoundException {
        CompraEntity entity = compraService.updateCompra(id, toCompraEntity(dto));
        return toCompraDetailDTO(entity);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException {
        compraService.deleteCompra(id);
    }

    private CompraEntity toCompraEntity(CompraDTO dto) {
        CompraEntity entity = modelMapper.map(dto, CompraEntity.class);
        entity.setObervaciones(dto.getObservaciones());
        return entity;
    }

    private CompraDetailDTO toCompraDetailDTO(CompraEntity entity) {
        CompraDetailDTO dto = modelMapper.map(entity, CompraDetailDTO.class);
        dto.setObservaciones(entity.getObervaciones());
        // ModelMapper reutiliza este mismo DTO como detalle.compra, lo que crea un
        // ciclo compra -> detalles -> compra que rompe la serializacion JSON
        dto.getDetalles().forEach(detalle -> detalle.setCompra(null));
        return dto;
    }

    @GetMapping("/buscar")
    public List<CompraDetailDTO> buscar(
            @RequestParam(required = false) String proveedor,
            @RequestParam(required = false) String articulo) {
        return compraService.buscar(proveedor, articulo)
                .stream()
                .map(this::toCompraDetailDTO)
                .collect(Collectors.toList());
    }
}
