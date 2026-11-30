package com.example.gia.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gia.entities.CajaFuerteEntity;
import com.example.gia.entities.EstadoCajaFuerte;
import com.example.gia.entities.MaterialEntity;
import com.example.gia.entities.TipoMaterial;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.MaterialRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MaterialService {
    @Autowired
    private MaterialRepository materialRepository;

    private TextoUtils textoUtils = new TextoUtils();

    /*
     * RN03: si el material ya existe (mismo nombre, sin distinguir mayusculas) no
     * se crea un registro nuevo; se incrementa la cantidad del existente.
     */
    @Transactional
    public MaterialEntity createMaterial(MaterialEntity material) throws IllegalOperationException {
        log.info("Iniciando creacion de material");
        if (material == null || TextoUtils.normalizar(material.getNombre()) == null
                || material.getTipo() == null || material.getCantidad() == null || material.getCantidad() <= 0) {
            throw new IllegalOperationException("Nombre, tipo y cantidad (mayor a cero) de material son obligatorios");
        }
        String nombre = material.getNombre().trim();

        MaterialEntity existente = materialRepository.findFirstByNombreIgnoreCase(nombre);
        if (existente != null) {
            int actual = existente.getCantidad() == null ? 0 : existente.getCantidad();
            existente.setCantidad(actual + material.getCantidad());
            log.info("Material '{}' ya existe, se incrementa su cantidad a {}", nombre, existente.getCantidad());
            return materialRepository.save(existente);
        }

        material.setId(null);
        material.setNombre(nombre);
        return materialRepository.save(material);
    }

    @Transactional
    public MaterialEntity updateMaterial(Long id, MaterialEntity material) throws EntityNotFoundException {
        Optional<MaterialEntity> materialOptional = materialRepository.findById(id);
        if (materialOptional.isEmpty()) {
            throw new EntityNotFoundException("material no encontrado");
        }
        MaterialEntity existing = materialOptional.get();
        if (material.getNombre() != null) {
            existing.setNombre(material.getNombre());
        }
        if (material.getCantidad() != null && material.getCantidad() != 0) {
            existing.setCantidad(material.getCantidad());
        }
        if (material.getTipo() != null) {
            existing.setTipo(material.getTipo());
        }
        return materialRepository.save(existing);
    }

    @Transactional
    public void deleteMaterial(Long id) throws EntityNotFoundException {
        if (materialRepository.findById(id).isEmpty()) {
            throw new EntityNotFoundException("material no encontrado");
        }
        materialRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public MaterialEntity getByNombre(String nombre) {
        return materialRepository.findByNombre(nombre);
    }

    @Transactional(readOnly = true)
    public List<MaterialEntity> getByTipo(TipoMaterial tipo) {
        return materialRepository.findByTipo(tipo);
    }

    @Transactional(readOnly = true)
    public List<MaterialEntity> buscar(TipoMaterial tipo, String nombre) {
        String normalizada = textoUtils.normalizar(nombre);
        String patron = "%" + (normalizada == null ? "" : normalizada.toLowerCase()) + "%";
        return materialRepository.buscar(tipo, patron);
    }


}
