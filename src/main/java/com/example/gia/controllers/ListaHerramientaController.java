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

import com.example.gia.dtos.ListaHerramientaDTO;
import com.example.gia.entities.ListaHerramientaEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.services.ListaHerramientaService;

@RestController
@RequestMapping("lista_herramienta")
public class ListaHerramientaController {

    @Autowired
    private ListaHerramientaService listaHerramientaService;

    @Autowired
    private ModelMapper modelMapper;

    @GetMapping("/modelo/{referencia}")
    @ResponseStatus(code = HttpStatus.OK)
    public List<ListaHerramientaDTO> getByModeloReferencia(@PathVariable String referencia)
            throws EntityNotFoundException {
        return listaHerramientaService.getByModeloReferencia(referencia).stream()
                .map(lista -> modelMapper.map(lista, ListaHerramientaDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/herramienta/{herramientaId}")
    @ResponseStatus(code = HttpStatus.OK)
    public List<ListaHerramientaDTO> getByHerramientaId(@PathVariable Long herramientaId)
            throws EntityNotFoundException {
        return listaHerramientaService.getByHerramientaId(herramientaId).stream()
                .map(lista -> modelMapper.map(lista, ListaHerramientaDTO.class))
                .collect(Collectors.toList());
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public ListaHerramientaDTO create(@RequestBody ListaHerramientaDTO dto)
            throws IllegalOperationException {
        ListaHerramientaEntity entity = listaHerramientaService
                .createListaHerramienta(modelMapper.map(dto, ListaHerramientaEntity.class));
        return modelMapper.map(entity, ListaHerramientaDTO.class);
    }

    @PutMapping("/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public ListaHerramientaDTO update(@PathVariable Long id, @RequestBody ListaHerramientaDTO dto)
            throws EntityNotFoundException {
        ListaHerramientaEntity entity = listaHerramientaService
                .updateListaHerramienta(id, modelMapper.map(dto, ListaHerramientaEntity.class));
        return modelMapper.map(entity, ListaHerramientaDTO.class);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException {
        listaHerramientaService.deleteListaHerramienta(id);
    }
}
