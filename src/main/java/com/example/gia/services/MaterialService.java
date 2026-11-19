package com.example.gia.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    public MaterialEntity createMaterial(MaterialEntity material) throws IllegalOperationException {
        log.info("Iniciando creacion de material");
        if (material != null && material.getNombre() != null && !material.getNombre().isBlank()
                && material.getTipo() != null && material.getCantidad() > 0) {
            return materialRepository.save(material);
        }
        throw new IllegalOperationException("Nombre, tipo y cantidad de material son obligatorios");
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
        if (material.getCantidad() != 0) {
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
    public MaterialEntity buscarPorNombre(String nombre) {
        return materialRepository.findByNombre(nombre);
    }

    @Transactional(readOnly = true)
    public List<MaterialEntity> buscarPorTipo(TipoMaterial tipo) {
        return materialRepository.findByTipo(tipo);
    }
}
