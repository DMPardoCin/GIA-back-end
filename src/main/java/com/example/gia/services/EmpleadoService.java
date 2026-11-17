package com.example.gia.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gia.entities.CargoEmpleado;
import com.example.gia.entities.EmpleadoEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.EmpleadoRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class EmpleadoService {
    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Transactional
    public EmpleadoEntity createEmpleado(EmpleadoEntity empleado) throws IllegalOperationException {
        log.info("Iniciando creacion de empleado");
        if (empleado != null && empleado.getNombre() != null && !empleado.getNombre().isBlank()
                && empleado.getEmail() != null && !empleado.getEmail().isBlank()
                && empleado.getTelefono() != null && !empleado.getTelefono().isBlank()
                && empleado.getCedula() != null && !empleado.getCedula().isBlank()
                && empleado.getCargo() != null) {
            return empleadoRepository.save(empleado);
        }
        throw new IllegalOperationException("Todos los campos obligatorios del empleado deben estar llenos");
    }

    @Transactional
    public EmpleadoEntity updateEmpleado(Long id, EmpleadoEntity empleado) throws EntityNotFoundException {
        Optional<EmpleadoEntity> empleadoOptional = empleadoRepository.findById(id);
        if (empleadoOptional.isEmpty()) {
            throw new EntityNotFoundException("empleado no encontrado");
        }
        EmpleadoEntity existing = empleadoOptional.get();
        if (empleado.getNombre() != null) {
            existing.setNombre(empleado.getNombre());
        }
        if (empleado.getEmail() != null) {
            existing.setEmail(empleado.getEmail());
        }
        if (empleado.getTelefono() != null) {
            existing.setTelefono(empleado.getTelefono());
        }
        if (empleado.getCedula() != null) {
            existing.setCedula(empleado.getCedula());
        }
        if (empleado.getCargo() != null) {
            existing.setCargo(empleado.getCargo());
        }
        return empleadoRepository.save(existing);
    }

    @Transactional
    public void deleteEmpleado(Long id) throws EntityNotFoundException {
        if (empleadoRepository.findById(id).isEmpty()) {
            throw new EntityNotFoundException("empleado no encontrado");
        }
        empleadoRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public EmpleadoEntity buscarPorCedula(String cedula) {
        return empleadoRepository.findByCedula(cedula);
    }

    @Transactional(readOnly = true)
    public EmpleadoEntity buscarPorEmail(String email) {
        return empleadoRepository.findByEmail(email);
    }

    @Transactional(readOnly = true)
    public EmpleadoEntity buscarPorTelefono(String telefono) {
        return empleadoRepository.findByTelefono(telefono);
    }

    @Transactional(readOnly = true)
    public List<EmpleadoEntity> buscarPorCargo(CargoEmpleado cargo) {
        return empleadoRepository.findByCargo(cargo);
    }
}
