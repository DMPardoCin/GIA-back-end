package com.example.gia.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gia.entities.PrestamoHerramientaEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.PrestamoHerramientaRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class PrestamoHerramientaService {
    @Autowired
    private PrestamoHerramientaRepository prestamoHerramientaRepository;

    private TextoUtils textoUtils = new TextoUtils();

    @Transactional
    public PrestamoHerramientaEntity createPrestamoHerramienta(PrestamoHerramientaEntity prestamo)
            throws IllegalOperationException {
        log.info("Iniciando creacion de prestamo de herramienta");
        if (prestamo != null && prestamo.getFechaPrestamo() != null
                && prestamo.getEmpleado() != null && prestamo.getHerramienta() != null) {
            return prestamoHerramientaRepository.save(prestamo);
        }
        throw new IllegalOperationException("Fecha, empleado y herramienta son obligatorios");
    }

    @Transactional
    public PrestamoHerramientaEntity updatePrestamoHerramienta(Long id, PrestamoHerramientaEntity prestamo)
            throws EntityNotFoundException {
        Optional<PrestamoHerramientaEntity> prestamoOptional = prestamoHerramientaRepository.findById(id);
        if (prestamoOptional.isEmpty()) {
            throw new EntityNotFoundException("prestamo de herramienta no encontrado");
        }
        PrestamoHerramientaEntity existing = prestamoOptional.get();
        if (prestamo.getFechaPrestamo() != null) {
            existing.setFechaPrestamo(prestamo.getFechaPrestamo());
        }
        if (prestamo.getFechaDevolucion() != null) {
            existing.setFechaDevolucion(prestamo.getFechaDevolucion());
        }
        if (prestamo.getObservaciones() != null) {
            existing.setObservaciones(prestamo.getObservaciones());
        }
        if (prestamo.getEmpleado() != null) {
            existing.setEmpleado(prestamo.getEmpleado());
        }
        if (prestamo.getHerramienta() != null) {
            existing.setHerramienta(prestamo.getHerramienta());
        }
        return prestamoHerramientaRepository.save(existing);
    }

    @Transactional
    public void deletePrestamoHerramienta(Long id) throws EntityNotFoundException {
        if (prestamoHerramientaRepository.findById(id).isEmpty()) {
            throw new EntityNotFoundException("prestamo de herramienta no encontrado");
        }
        prestamoHerramientaRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<PrestamoHerramientaEntity> getByFechaPrestamo(LocalDate fecha) {
        return prestamoHerramientaRepository.findByFechaPrestamo(fecha);
    }

    @Transactional(readOnly = true)
    public List<PrestamoHerramientaEntity> getByEmpleadoId(Long empleadoId) {
        return prestamoHerramientaRepository.findByEmpleadoId(empleadoId);
    }

    @Transactional(readOnly = true)
    public List<PrestamoHerramientaEntity> getByHerramientaId(Long herramientaId) {
        return prestamoHerramientaRepository.findByHerramientaId(herramientaId);
    }

    @Transactional(readOnly = true)
    public List<PrestamoHerramientaEntity> buscar(String herramienta, String empleado) {
        String normalizada = textoUtils.normalizar(herramienta);
        String patron = "%" + (normalizada == null ? "" : normalizada.toLowerCase()) + "%";

        String normalizadaE = textoUtils.normalizar(empleado);
        String patronE = "%" + (normalizadaE == null ? "" : normalizadaE.toLowerCase()) + "%";
        return prestamoHerramientaRepository.buscar(patron, patronE);
    }
}
