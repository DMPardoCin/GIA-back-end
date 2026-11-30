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
import com.example.gia.dtos.ProveedorDTO;
import com.example.gia.entities.MaterialEntity;
import com.example.gia.entities.ProveedorEntity;
import com.example.gia.entities.TipoMaterial;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.services.ProveedorService;

@RestController
@RequestMapping("proveedor")
public class ProveedorController {

    @Autowired
    private ProveedorService proveedorService;

    @Autowired
    private ModelMapper modelMapper;

    @GetMapping("/nit/{nit}")
    @ResponseStatus(code = HttpStatus.OK)
    public ProveedorDTO buscarPorNIT(@PathVariable String nit) {
        return modelMapper.map(proveedorService.buscarPorNIT(nit), ProveedorDTO.class);
    }

    @GetMapping("/nombre/{nombre}")
    @ResponseStatus(code = HttpStatus.OK)
    public ProveedorDTO buscarPorNombre(@PathVariable String nombre) {
        return modelMapper.map(proveedorService.buscarPorNombre(nombre), ProveedorDTO.class);
    }

    @GetMapping("/email/{email}")
    @ResponseStatus(code = HttpStatus.OK)
    public ProveedorDTO buscarPorEmail(@PathVariable String email) {
        return modelMapper.map(proveedorService.buscarPorEmail(email), ProveedorDTO.class);
    }

    @GetMapping("/telefono/{telefono}")
    @ResponseStatus(code = HttpStatus.OK)
    public ProveedorDTO buscarPorTelefono(@PathVariable String telefono) {
        return modelMapper.map(proveedorService.buscarPorTelefono(telefono), ProveedorDTO.class);
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public ProveedorDTO create(@RequestBody ProveedorDTO dto) throws IllegalOperationException {
        ProveedorEntity entity = proveedorService.createProveedor(modelMapper.map(dto, ProveedorEntity.class));
        return modelMapper.map(entity, ProveedorDTO.class);
    }

    @PutMapping("/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public ProveedorDTO update(@PathVariable Long id, @RequestBody ProveedorDTO dto)
            throws EntityNotFoundException {
        ProveedorEntity entity = proveedorService.updateProveedor(id, modelMapper.map(dto, ProveedorEntity.class));
        return modelMapper.map(entity, ProveedorDTO.class);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException {
        proveedorService.deleteProveedor(id);
    }

    @GetMapping("/buscar")
    @ResponseStatus(code = HttpStatus.OK)
    public List<ProveedorDTO> buscar(// parametros
            @RequestParam(required = false) String nombre) {
        return proveedorService.buscar(nombre)
                .stream()
                .map(this::tProveedorDTO)
                .collect(Collectors.toList());
    }

    private ProveedorDTO tProveedorDTO(ProveedorEntity entity) {
        return modelMapper.map(entity, ProveedorDTO.class);
    }
}
