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

import com.example.gia.dtos.HerramientaDTO;
import com.example.gia.dtos.HerraminetaDetailDTO;
import com.example.gia.dtos.MaterialDTO;
import com.example.gia.entities.HerramientaEntity;
import com.example.gia.entities.MaterialEntity;
import com.example.gia.entities.TipoHerramienta;
import com.example.gia.entities.TipoMaterial;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.services.HerramientaService;

@RestController
@RequestMapping("herramienta")
public class HerramientaController {

    @Autowired
    private HerramientaService herramientaService;

    @Autowired
    private ModelMapper modelMapper;

    @GetMapping("/nombre/{nombre}")
    @ResponseStatus(code = HttpStatus.OK)
    public HerraminetaDetailDTO getByNombre(@PathVariable String nombre) throws EntityNotFoundException {
        return toHerramientaDetailDTO(herramientaService.getByNombre(nombre));
    }

    @GetMapping("/tipo/{tipo}")
    @ResponseStatus(code = HttpStatus.OK)
    public List<HerraminetaDetailDTO> getByTipo(@PathVariable TipoHerramienta tipo)
            throws EntityNotFoundException {
        return herramientaService.getByTipo(tipo).stream().map(this::toHerramientaDetailDTO)
                .collect(Collectors.toList());
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public HerraminetaDetailDTO create(@RequestBody HerraminetaDetailDTO dto)
            throws IllegalOperationException {
        HerramientaEntity entity = herramientaService
                .createHerramienta(modelMapper.map(dto, HerramientaEntity.class));
        return toHerramientaDetailDTO(entity);
    }

    @PutMapping("/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public HerraminetaDetailDTO update(@PathVariable Long id, @RequestBody HerraminetaDetailDTO dto)
            throws EntityNotFoundException, IllegalOperationException {
        HerramientaEntity entity = herramientaService
                .updateHerramienta(id, modelMapper.map(dto, HerramientaEntity.class));
        return toHerramientaDetailDTO(entity);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException {
        herramientaService.deleteHerramienta(id);
    }

    private HerraminetaDetailDTO toHerramientaDetailDTO(HerramientaEntity entity) {
        return modelMapper.map(entity, HerraminetaDetailDTO.class);
    }

    @GetMapping("/buscar")
    @ResponseStatus(code = HttpStatus.OK)
    public List<HerramientaDTO> buscar(// parametros
            @RequestParam(required = false) TipoHerramienta tipo,
            @RequestParam(required = false) String nombre) {
        return herramientaService.buscar(tipo, nombre)
                .stream()
                .map(this::toHerramientaDTO)
                .collect(Collectors.toList());
    }

    private HerramientaDTO toHerramientaDTO(HerramientaEntity entity) {
        return modelMapper.map(entity, HerramientaDTO.class);
    }


}
