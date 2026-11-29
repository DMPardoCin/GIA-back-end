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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.gia.dtos.ListaMaterialDTO;
import com.example.gia.entities.ListaMaterialEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.services.ListaMaterialService;

@RestController
@RequestMapping("lista_material")
public class ListaMaterialController {

    @Autowired
    private ListaMaterialService listaMaterialService;

    @Autowired
    private ModelMapper modelMapper;

    @GetMapping("/modelo/{referencia}")
    @ResponseStatus(code = HttpStatus.OK)
    public List<ListaMaterialDTO> getByModelo(@PathVariable String referencia) {
        return listaMaterialService.getByModelo(referencia).stream()
                .map(lista -> modelMapper.map(lista, ListaMaterialDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/material/{materialId}")
    @ResponseStatus(code = HttpStatus.OK)
    public List<ListaMaterialDTO> getByMaterial(@PathVariable Long materialId) {
        return listaMaterialService.getByMaterial(materialId).stream()
                .map(lista -> modelMapper.map(lista, ListaMaterialDTO.class))
                .collect(Collectors.toList());
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public ListaMaterialDTO create(@RequestBody ListaMaterialDTO dto)
            throws IllegalOperationException {
        ListaMaterialEntity entity = listaMaterialService
                .createListaMaterial(modelMapper.map(dto, ListaMaterialEntity.class));
        return modelMapper.map(entity, ListaMaterialDTO.class);
    }

    @PutMapping("/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public ListaMaterialDTO update(@PathVariable Long id, @RequestBody ListaMaterialDTO dto)
            throws EntityNotFoundException {
        ListaMaterialEntity entity = listaMaterialService
                .updateListaMaterial(id, modelMapper.map(dto, ListaMaterialEntity.class));
        return modelMapper.map(entity, ListaMaterialDTO.class);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException {
        listaMaterialService.deleteListaMaterial(id);
    }
}
