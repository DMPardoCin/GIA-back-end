package com.example.gia.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gia.entities.EmpleadoEntity;
import com.example.gia.entities.RolUsuario;
import com.example.gia.entities.UsuarioEntity;
import com.example.gia.exceptions.CredencialesInvalidasException;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.EmpleadoRepository;
import com.example.gia.repositories.UsuarioRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UsuarioService {
    private static final int LONGITUD_MINIMA_PASSWORD = 8;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EmpleadoRepository empleadoRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional
    public UsuarioEntity createUsuario(UsuarioEntity usuario) throws IllegalOperationException {
        log.info("Iniciando creacion de usuario");
        if (usuario == null) {
            throw new IllegalOperationException("Los datos del usuario son obligatorios");
        }
        String username = validarUsername(usuario.getUsername());
        if (usuarioRepository.existsByUsernameIgnoreCase(username)) {
            throw new IllegalOperationException("Ya existe un usuario con ese nombre de usuario");
        }
        validarPassword(usuario.getPassword());
        EmpleadoEntity empleado = buscarEmpleado(usuario.getEmpleado());
        if (empleado.getRol() == null) {
            throw new IllegalOperationException("El empleado no tiene un rol asignado; asignelo antes de crear su usuario");
        }
        if (usuarioRepository.existsByEmpleadoId(empleado.getId())) {
            throw new IllegalOperationException("El empleado ya tiene un usuario asignado");
        }

        usuario.setId(null);
        usuario.setUsername(username);
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setEmpleado(empleado);
        UsuarioEntity guardado = usuarioRepository.save(usuario);
        log.info("Termina creacion de usuario {} con rol {}", guardado.getUsername(), empleado.getRol());
        return guardado;
    }

    /*
     * Actualiza solo los campos enviados. La contraseña se cambia si viene en la
     * peticion; si no, se conserva la actual.
     */
    @Transactional
    public UsuarioEntity updateUsuario(Long id, UsuarioEntity usuario)
            throws EntityNotFoundException, IllegalOperationException {
        Optional<UsuarioEntity> usuarioOptional = usuarioRepository.findById(id);
        if (usuarioOptional.isEmpty()) {
            throw new EntityNotFoundException("usuario no encontrado");
        }
        UsuarioEntity existing = usuarioOptional.get();

        if (usuario.getUsername() != null) {
            String username = validarUsername(usuario.getUsername());
            if (!username.equalsIgnoreCase(existing.getUsername())
                    && usuarioRepository.existsByUsernameIgnoreCase(username)) {
                throw new IllegalOperationException("Ya existe un usuario con ese nombre de usuario");
            }
            existing.setUsername(username);
        }
        if (usuario.getPassword() != null) {
            validarPassword(usuario.getPassword());
            existing.setPassword(passwordEncoder.encode(usuario.getPassword()));
        }
        if (usuario.getEmpleado() != null && usuario.getEmpleado().getId() != null
                && !usuario.getEmpleado().getId().equals(existing.getEmpleado().getId())) {
            EmpleadoEntity empleado = buscarEmpleado(usuario.getEmpleado());
            if (usuarioRepository.existsByEmpleadoId(empleado.getId())) {
                throw new IllegalOperationException("El empleado ya tiene un usuario asignado");
            }
            existing.setEmpleado(empleado);
        }
        return usuarioRepository.save(existing);
    }

    @Transactional
    public void deleteUsuario(Long id) throws EntityNotFoundException, IllegalOperationException {
        Optional<UsuarioEntity> usuarioOptional = usuarioRepository.findById(id);
        if (usuarioOptional.isEmpty()) {
            throw new EntityNotFoundException("usuario no encontrado");
        }
        // Evita dejar el sistema sin ningun administrador que pueda iniciar sesion
        if (usuarioOptional.get().getEmpleado().getRol() == RolUsuario.ADMINISTRADOR
                && usuarioRepository.findByEmpleadoRol(RolUsuario.ADMINISTRADOR).size() <= 1) {
            throw new IllegalOperationException("No se puede eliminar el ultimo usuario administrador");
        }
        usuarioRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<UsuarioEntity> getAll() {
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public UsuarioEntity getById(Long id) throws EntityNotFoundException {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("usuario no encontrado"));
    }

    @Transactional(readOnly = true)
    public List<UsuarioEntity> getByRol(RolUsuario rol) {
        return usuarioRepository.findByEmpleadoRol(rol);
    }

    /*
     * Valida usuario y contraseña. Usa el mismo mensaje en ambos casos para no
     * revelar si el nombre de usuario existe.
     */
    @Transactional(readOnly = true)
    public UsuarioEntity login(String username, String password) throws CredencialesInvalidasException {
        String nombre = TextoUtils.normalizar(username);
        if (nombre == null || password == null) {
            throw new CredencialesInvalidasException("Usuario o contraseña incorrectos");
        }
        UsuarioEntity usuario = usuarioRepository.findByUsernameIgnoreCase(nombre);
        if (usuario == null || !passwordEncoder.matches(password, usuario.getPassword())) {
            log.info("Intento de inicio de sesion fallido para {}", nombre);
            throw new CredencialesInvalidasException("Usuario o contraseña incorrectos");
        }
        log.info("Inicio de sesion de {} con rol {}", usuario.getUsername(), usuario.getEmpleado().getRol());
        return usuario;
    }

    private String validarUsername(String username) throws IllegalOperationException {
        String normalizado = TextoUtils.normalizar(username);
        if (normalizado == null) {
            throw new IllegalOperationException("El nombre de usuario es obligatorio");
        }
        if (normalizado.contains(" ")) {
            throw new IllegalOperationException("El nombre de usuario no puede tener espacios");
        }
        return normalizado;
    }

    private void validarPassword(String password) throws IllegalOperationException {
        if (password == null || password.length() < LONGITUD_MINIMA_PASSWORD) {
            throw new IllegalOperationException(
                    "La contraseña debe tener al menos " + LONGITUD_MINIMA_PASSWORD + " caracteres");
        }
    }

    private EmpleadoEntity buscarEmpleado(EmpleadoEntity empleado) throws IllegalOperationException {
        if (empleado == null || empleado.getId() == null) {
            throw new IllegalOperationException("El empleado es obligatorio");
        }
        return empleadoRepository.findById(empleado.getId())
                .orElseThrow(() -> new IllegalOperationException("El empleado no existe"));
    }
}
