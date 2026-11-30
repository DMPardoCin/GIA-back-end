package com.example.gia.controllers;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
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

import com.example.gia.dtos.CajaFuerteDetailDTO;
import com.example.gia.dtos.PrestamoHerramientaDTO;
import com.example.gia.entities.CajaFuerteEntity;
import com.example.gia.entities.EstadoCajaFuerte;
import com.example.gia.entities.PrestamoHerramientaEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.services.PrestamoHerramientaService;

@RestController
@RequestMapping("prestamo_herramienta")
public class PrestamoHerramientaController {

    @Autowired
    private PrestamoHerramientaService prestamoHerramientaService;

    @Autowired
    private ModelMapper modelMapper;

    @GetMapping("/fecha")
    @ResponseStatus(code = HttpStatus.OK)
    public List<PrestamoHerramientaDTO> getByFechaPrestamo(@RequestParam LocalDate fecha) {
        return prestamoHerramientaService.getByFechaPrestamo(fecha).stream()
                .map(prestamo -> modelMapper.map(prestamo, PrestamoHerramientaDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/empleado/{empleadoId}")
    @ResponseStatus(code = HttpStatus.OK)
    public List<PrestamoHerramientaDTO> getByEmpleadoId(@PathVariable Long empleadoId) {
        return prestamoHerramientaService.getByEmpleadoId(empleadoId).stream()
                .map(prestamo -> modelMapper.map(prestamo, PrestamoHerramientaDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/herramienta/{herramientaId}")
    @ResponseStatus(code = HttpStatus.OK)
    public List<PrestamoHerramientaDTO> getByHerramientaId(@PathVariable Long herramientaId) {
        return prestamoHerramientaService.getByHerramientaId(herramientaId).stream()
                .map(prestamo -> modelMapper.map(prestamo, PrestamoHerramientaDTO.class))
                .collect(Collectors.toList());
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public PrestamoHerramientaDTO create(@RequestBody PrestamoHerramientaDTO dto)
            throws IllegalOperationException {
        PrestamoHerramientaEntity entity = prestamoHerramientaService
                .createPrestamoHerramienta(modelMapper.map(dto, PrestamoHerramientaEntity.class));
        return modelMapper.map(entity, PrestamoHerramientaDTO.class);
    }

    @PutMapping("/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public PrestamoHerramientaDTO update(@PathVariable Long id, @RequestBody PrestamoHerramientaDTO dto)
            throws EntityNotFoundException, IllegalOperationException {
        PrestamoHerramientaEntity entity = prestamoHerramientaService
                .updatePrestamoHerramienta(id, modelMapper.map(dto, PrestamoHerramientaEntity.class));
        return modelMapper.map(entity, PrestamoHerramientaDTO.class);
    }

    // RN04: registra la devolucion de la herramienta (fecha opcional, por defecto hoy)
    @PutMapping("/{id}/devolucion")
    @ResponseStatus(code = HttpStatus.OK)
    public PrestamoHerramientaDTO devolver(@PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha)
            throws EntityNotFoundException, IllegalOperationException {
        return modelMapper.map(prestamoHerramientaService.devolverHerramienta(id, fecha),
                PrestamoHerramientaDTO.class);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException {
        prestamoHerramientaService.deletePrestamoHerramienta(id);
    }

    @GetMapping("/buscar")
    @ResponseStatus(code = HttpStatus.OK)
    public List<PrestamoHerramientaDTO> buscar(// parametros
            @RequestParam(required = false) String herramienta,
            @RequestParam(required = false) String empleado) {
        return prestamoHerramientaService.buscar(herramienta, empleado)
                .stream()
                .map(this::toPrestamoHerramientaDTO)
                .collect(Collectors.toList());
    }

    private PrestamoHerramientaDTO toPrestamoHerramientaDTO(PrestamoHerramientaEntity entity) {
        return modelMapper.map(entity, PrestamoHerramientaDTO.class);
    }
    
}
