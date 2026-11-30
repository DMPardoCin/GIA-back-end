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

import com.example.gia.dtos.LoginDTO;
import com.example.gia.dtos.UsuarioDTO;
import com.example.gia.entities.RolUsuario;
import com.example.gia.entities.UsuarioEntity;
import com.example.gia.exceptions.CredencialesInvalidasException;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.services.UsuarioService;

@RestController
@RequestMapping("usuario")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ModelMapper modelMapper;

    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    public List<UsuarioDTO> findAll() {
        return usuarioService.getAll().stream()
                .map(this::toUsuarioDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public UsuarioDTO findById(@PathVariable Long id) throws EntityNotFoundException {
        return toUsuarioDTO(usuarioService.getById(id));
    }

    @GetMapping("/rol/{rol}")
    @ResponseStatus(code = HttpStatus.OK)
    public List<UsuarioDTO> findByRol(@PathVariable RolUsuario rol) {
        return usuarioService.getByRol(rol).stream()
                .map(this::toUsuarioDTO)
                .collect(Collectors.toList());
    }

    // Lista de roles con sus modulos, para el select del formulario de usuarios
    @GetMapping("/roles")
    @ResponseStatus(code = HttpStatus.OK)
    public List<UsuarioDTO> roles() {
        return List.of(RolUsuario.values()).stream().map(rol -> {
            UsuarioDTO dto = new UsuarioDTO();
            dto.setRol(rol);
            dto.setModulos(rol.getModulos());
            return dto;
        }).collect(Collectors.toList());
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public UsuarioDTO create(@RequestBody UsuarioDTO dto) throws IllegalOperationException {
        return toUsuarioDTO(usuarioService.createUsuario(toUsuarioEntity(dto)));
    }

    @PutMapping("/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public UsuarioDTO update(@PathVariable Long id, @RequestBody UsuarioDTO dto)
            throws EntityNotFoundException, IllegalOperationException {
        return toUsuarioDTO(usuarioService.updateUsuario(id, toUsuarioEntity(dto)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException, IllegalOperationException {
        usuarioService.deleteUsuario(id);
    }

    /*
     * Valida las credenciales y devuelve el usuario con su rol y los modulos
     * permitidos. Responde 401 si el usuario o la contraseña no son correctos.
     */
    @PostMapping("/login")
    @ResponseStatus(code = HttpStatus.OK)
    public UsuarioDTO login(@RequestBody LoginDTO dto) throws CredencialesInvalidasException {
        return toUsuarioDTO(usuarioService.login(dto.getUsername(), dto.getPassword()));
    }

    private UsuarioEntity toUsuarioEntity(UsuarioDTO dto) {
        UsuarioEntity entity = modelMapper.map(dto, UsuarioEntity.class);
        entity.setPassword(dto.getPassword());
        return entity;
    }

    private UsuarioDTO toUsuarioDTO(UsuarioEntity entity) {
        UsuarioDTO dto = modelMapper.map(entity, UsuarioDTO.class);
        dto.setPassword(null);
        RolUsuario rol = entity.getEmpleado() == null ? null : entity.getEmpleado().getRol();
        dto.setRol(rol);
        dto.setModulos(rol == null ? List.of() : rol.getModulos());
        return dto;
    }
}
