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

import com.example.gia.dtos.MaterialDTO;

import com.example.gia.entities.MaterialEntity;
import com.example.gia.entities.TipoMaterial;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.services.MaterialService;

@RestController
@RequestMapping("material")
public class MaterialController {

    @Autowired
    private MaterialService materialService;

    @Autowired
    private ModelMapper modelMapper;

    @GetMapping("/nombre/{nombre}")
    @ResponseStatus(code = HttpStatus.OK)
    public MaterialDTO getByNombre(@PathVariable String nombre) {
        return modelMapper.map(materialService.getByNombre(nombre), MaterialDTO.class);
    }

    @GetMapping("/tipo/{tipo}")
    @ResponseStatus(code = HttpStatus.OK)
    public List<MaterialDTO> getByTipo(@PathVariable TipoMaterial tipo) {
        return materialService.getByTipo(tipo).stream()
                .map(material -> modelMapper.map(material, MaterialDTO.class))
                .collect(Collectors.toList());
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public MaterialDTO create(@RequestBody MaterialDTO dto) throws IllegalOperationException {
        MaterialEntity entity = materialService.createMaterial(modelMapper.map(dto, MaterialEntity.class));
        return modelMapper.map(entity, MaterialDTO.class);
    }

    @PutMapping("/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public MaterialDTO update(@PathVariable Long id, @RequestBody MaterialDTO dto) throws EntityNotFoundException {
        MaterialEntity entity = materialService.updateMaterial(id, modelMapper.map(dto, MaterialEntity.class));
        return modelMapper.map(entity, MaterialDTO.class);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException {
        materialService.deleteMaterial(id);
    }

    @GetMapping("/buscar")
    @ResponseStatus(code = HttpStatus.OK)
    public List<MaterialDTO> buscar(// parametros
            @RequestParam(required = false) TipoMaterial tipo,
            @RequestParam(required = false) String nombre) {
        return materialService.buscar(tipo, nombre)
                .stream()
                .map(this::toMaterialDTO)
                .collect(Collectors.toList());
    }

    private MaterialDTO toMaterialDTO(MaterialEntity entity) {
        return modelMapper.map(entity, MaterialDTO.class);
    }
}
