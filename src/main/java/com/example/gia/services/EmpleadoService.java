package com.example.gia.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gia.entities.CargoEmpleado;
import com.example.gia.entities.EmpleadoEntity;
import com.example.gia.entities.RolUsuario;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.EmpleadoRepository;
import com.example.gia.repositories.UsuarioRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class EmpleadoService {
    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private TextoUtils textoUtils = new TextoUtils();

    @Transactional
    public EmpleadoEntity createEmpleado(EmpleadoEntity empleado) throws IllegalOperationException {
        log.info("Iniciando creacion de empleado");
        if (empleado != null && empleado.getNombre() != null && !empleado.getNombre().isBlank()
                && empleado.getEmail() != null && !empleado.getEmail().isBlank()
                && empleado.getTelefono() != null && !empleado.getTelefono().isBlank()
                && empleado.getCedula() != null && !empleado.getCedula().isBlank()
                && empleado.getCargo() != null) {
            // RN01: todo empleado debe tener exactamente un rol asignado
            if (empleado.getRol() == null) {
                throw new IllegalOperationException("El rol del empleado es obligatorio");
            }
            empleado.setId(null);
            return empleadoRepository.save(empleado);
        }
        throw new IllegalOperationException("Todos los campos obligatorios del empleado deben estar llenos");
    }

    @Transactional
    public EmpleadoEntity updateEmpleado(Long id, EmpleadoEntity empleado)
            throws EntityNotFoundException, IllegalOperationException {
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
        // RN01: el rol se puede cambiar pero nunca quitar (un rol nulo no modifica nada)
        if (empleado.getRol() != null && empleado.getRol() != existing.getRol()) {
            if (existing.getRol() == RolUsuario.ADMINISTRADOR) {
                validarNoEsUltimoAdministrador();
            }
            existing.setRol(empleado.getRol());
        }
        return empleadoRepository.save(existing);
    }

    /*
     * Elimina el empleado y su usuario de acceso, si tiene uno.
     */
    @Transactional
    public void deleteEmpleado(Long id) throws EntityNotFoundException, IllegalOperationException {
        Optional<EmpleadoEntity> empleadoOptional = empleadoRepository.findById(id);
        if (empleadoOptional.isEmpty()) {
            throw new EntityNotFoundException("empleado no encontrado");
        }
        if (empleadoOptional.get().getRol() == RolUsuario.ADMINISTRADOR) {
            validarNoEsUltimoAdministrador();
        }
        usuarioRepository.deleteByEmpleadoId(id);
        empleadoRepository.deleteById(id);
    }

    // Evita que el sistema quede sin ningun administrador
    private void validarNoEsUltimoAdministrador() throws IllegalOperationException {
        if (empleadoRepository.countByRol(RolUsuario.ADMINISTRADOR) <= 1) {
            throw new IllegalOperationException("No se puede quitar el ultimo administrador del sistema");
        }
    }

    @Transactional(readOnly = true)
    public EmpleadoEntity getByCedula(String cedula) throws EntityNotFoundException{
        EmpleadoEntity empleado=empleadoRepository.findByCedula(cedula);
        return empleado;
    }

    @Transactional(readOnly = true)
    public EmpleadoEntity getByEmail(String email) throws EntityNotFoundException{
        EmpleadoEntity empleado=empleadoRepository.findByEmail(email);
        return empleado;
    }

    @Transactional(readOnly = true)
    public EmpleadoEntity getByTelefono(String telefono) throws EntityNotFoundException{
        EmpleadoEntity empleado=empleadoRepository.findByTelefono(telefono);
        return empleado;
    }

    @Transactional(readOnly = true)
    public List<EmpleadoEntity> getByCargo(CargoEmpleado cargo) throws EntityNotFoundException{
        List<EmpleadoEntity> empleados=empleadoRepository.findByCargo(cargo);
        if(empleados.isEmpty()){
            throw new EntityNotFoundException("no existen empleados con este cargo");
        }
        return empleados;
    }

    @Transactional(readOnly = true)
    public List<EmpleadoEntity> buscar(String nombre, CargoEmpleado cargo, String correo) {
        String nombreNormalizado = textoUtils.normalizar(nombre);
        String patronNombre = "%" + (nombreNormalizado == null ? "" : nombreNormalizado.toLowerCase()) + "%";

        String correoNormalizado = textoUtils.normalizar(correo);
        String patronCorreo = "%" + (correoNormalizado == null ? "" : correoNormalizado.toLowerCase()) + "%";

        return empleadoRepository.buscar(patronNombre, cargo, patronCorreo);
    }
}
