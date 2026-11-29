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

import com.example.gia.dtos.DetalleSolicitudCompraDTO;
import com.example.gia.entities.DetalleSolicitudCompraEntity;
import com.example.gia.entities.TipoArticulo;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.services.DetalleSolicitudCompraService;

@RestController
@RequestMapping("detalle_solicitud_compra")
public class DetalleSolicitudCompraController {

    @Autowired
    private DetalleSolicitudCompraService detalleSolicitudCompraService;

    @Autowired
    private ModelMapper modelMapper;

    @GetMapping("/tipo")
    @ResponseStatus(code = HttpStatus.OK)
    public List<DetalleSolicitudCompraDTO> getByTipo(@RequestParam TipoArticulo tipo)
            throws EntityNotFoundException {
        return detalleSolicitudCompraService.getByTipo(tipo).stream()
                .map(detalle -> modelMapper.map(detalle, DetalleSolicitudCompraDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/buscar")
    @ResponseStatus(code = HttpStatus.OK)
    public List<DetalleSolicitudCompraDTO> getByNombreArticulo(@RequestParam String nombre)
            throws EntityNotFoundException {
        return detalleSolicitudCompraService.getByNombreArticulo(nombre).stream()
                .map(detalle -> modelMapper.map(detalle, DetalleSolicitudCompraDTO.class))
                .collect(Collectors.toList());
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public DetalleSolicitudCompraDTO create(@RequestBody DetalleSolicitudCompraDTO dto)
            throws IllegalOperationException {
        DetalleSolicitudCompraEntity entity = detalleSolicitudCompraService
                .createDetalleSolicitudCompra(modelMapper.map(dto, DetalleSolicitudCompraEntity.class));
        return modelMapper.map(entity, DetalleSolicitudCompraDTO.class);
    }

    @PutMapping("/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public DetalleSolicitudCompraDTO update(@PathVariable Long id, @RequestBody DetalleSolicitudCompraDTO dto)
            throws EntityNotFoundException {
        DetalleSolicitudCompraEntity entity = detalleSolicitudCompraService
                .updateDetalleSolicitudCompra(id, modelMapper.map(dto, DetalleSolicitudCompraEntity.class));
        return modelMapper.map(entity, DetalleSolicitudCompraDTO.class);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException {
        detalleSolicitudCompraService.deleteDetalleSolicitudCompra(id);
    }
}
