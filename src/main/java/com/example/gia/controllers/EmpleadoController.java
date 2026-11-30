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

import com.example.gia.dtos.EmpleadoDetailDTO;
import com.example.gia.entities.CargoEmpleado;
import com.example.gia.entities.EmpleadoEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.services.EmpleadoService;

@RestController
@RequestMapping("empleado")
public class EmpleadoController {

    @Autowired
    private EmpleadoService empleadoService;

    @Autowired
    private ModelMapper modelMapper;

    @GetMapping("/cedula/{cedula}")
    @ResponseStatus(code = HttpStatus.OK)
    public EmpleadoDetailDTO getByCedula(@PathVariable String cedula) throws EntityNotFoundException {
        return toEmpleadoDetailDTO(empleadoService.getByCedula(cedula));
    }

    @GetMapping("/email/{email}")
    @ResponseStatus(code = HttpStatus.OK)
    public EmpleadoDetailDTO getByEmail(@PathVariable String email) throws EntityNotFoundException {
        return toEmpleadoDetailDTO(empleadoService.getByEmail(email));
    }

    @GetMapping("/telefono/{telefono}")
    @ResponseStatus(code = HttpStatus.OK)
    public EmpleadoDetailDTO getByTelefono(@PathVariable String telefono) throws EntityNotFoundException {
        return toEmpleadoDetailDTO(empleadoService.getByTelefono(telefono));
    }

    @GetMapping("/cargo/{cargo}")
    @ResponseStatus(code = HttpStatus.OK)
    public List<EmpleadoDetailDTO> getByCargo(@PathVariable CargoEmpleado cargo) throws EntityNotFoundException {
        return empleadoService.getByCargo(cargo).stream().map(this::toEmpleadoDetailDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/buscar")
    @ResponseStatus(code = HttpStatus.OK)
    public List<EmpleadoDetailDTO> buscar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) CargoEmpleado cargo,
            @RequestParam(required = false) String correo) {
        return empleadoService.buscar(nombre, cargo, correo).stream()
                .map(this::toEmpleadoDetailDTO)
                .collect(Collectors.toList());
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public EmpleadoDetailDTO create(@RequestBody EmpleadoDetailDTO dto)
            throws IllegalOperationException {
        EmpleadoEntity entity = empleadoService.createEmpleado(modelMapper.map(dto, EmpleadoEntity.class));
        return toEmpleadoDetailDTO(entity);
    }

    @PutMapping("/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public EmpleadoDetailDTO update(@PathVariable Long id, @RequestBody EmpleadoDetailDTO dto)
            throws EntityNotFoundException, IllegalOperationException {
        EmpleadoEntity entity = empleadoService.updateEmpleado(id, modelMapper.map(dto, EmpleadoEntity.class));
        return toEmpleadoDetailDTO(entity);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException, IllegalOperationException {
        empleadoService.deleteEmpleado(id);
    }

    private EmpleadoDetailDTO toEmpleadoDetailDTO(EmpleadoEntity entity) {
        return modelMapper.map(entity, EmpleadoDetailDTO.class);
    }
}
