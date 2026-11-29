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

import com.example.gia.dtos.DetalleCompraDTO;
import com.example.gia.entities.DetalleCompraEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.services.DetalleCompraService;

@RestController
@RequestMapping("detalle_compra")
public class DetalleCompraController {

    @Autowired
    private DetalleCompraService detalleCompraService;

    @Autowired
    private ModelMapper modelMapper;

    @GetMapping("/proveedor/{proveedorId}")
    @ResponseStatus(code = HttpStatus.OK)
    public List<DetalleCompraDTO> getByProveedor(@PathVariable Long proveedorId) throws EntityNotFoundException {
        return detalleCompraService.getByProveedor(proveedorId).stream()
                .map(detalle -> modelMapper.map(detalle, DetalleCompraDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/buscar")
    @ResponseStatus(code = HttpStatus.OK)
    public List<DetalleCompraDTO> getByNombreArticulo(@RequestParam String nombreArticulo)
            throws EntityNotFoundException {
        return detalleCompraService.getByNombreArticulo(nombreArticulo).stream()
                .map(detalle -> modelMapper.map(detalle, DetalleCompraDTO.class))
                .collect(Collectors.toList());
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public DetalleCompraDTO create(@RequestBody DetalleCompraDTO dto)
            throws IllegalOperationException {
        DetalleCompraEntity entity = detalleCompraService
                .createDetalleCompra(modelMapper.map(dto, DetalleCompraEntity.class));
        return modelMapper.map(entity, DetalleCompraDTO.class);
    }

    @PutMapping("/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public DetalleCompraDTO update(@PathVariable Long id, @RequestBody DetalleCompraDTO dto)
            throws EntityNotFoundException {
        DetalleCompraEntity entity = detalleCompraService
                .updateDetalleCompra(id, modelMapper.map(dto, DetalleCompraEntity.class));
        return modelMapper.map(entity, DetalleCompraDTO.class);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException {
        detalleCompraService.deleteDetalleCompra(id);
    }
}
