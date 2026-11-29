package com.example.gia.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import com.example.gia.entities.CajaFuerteEntity;
import com.example.gia.entities.EstadoCajaFuerte;
import com.example.gia.entities.ModeloCajaFuerteEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.ModeloCajaFuerteRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ModeloCajaFuerteService {
    @Autowired
    private ModeloCajaFuerteRepository modeloCajaFuerteRepository;

    private TextoUtils textoUtils = new TextoUtils();

    @Transactional
    public ModeloCajaFuerteEntity createModeloCajaFuerte(ModeloCajaFuerteEntity modelo)
            throws IllegalOperationException {
        log.info("Iniciando creacion de modelo de caja fuerte");
        if (modelo != null && modelo.getReferencia() != null && !modelo.getReferencia().isBlank()
                && modelo.getDescripcion() != null && !modelo.getDescripcion().isBlank()
                && modelo.getCapacidad() != null && modelo.getPeso() != null
                && modelo.getAlto() != null && modelo.getAncho() != null) {
            return modeloCajaFuerteRepository.save(modelo);
        }
        throw new IllegalOperationException("Todos los campos obligatorios del modelo deben estar llenos");
    }

    @Transactional
    public ModeloCajaFuerteEntity updateModeloCajaFuerte(String referencia, ModeloCajaFuerteEntity modelo)
            throws EntityNotFoundException {
        Optional<ModeloCajaFuerteEntity> modeloOptional = modeloCajaFuerteRepository.findById(referencia);
        if (modeloOptional.isEmpty()) {
            throw new EntityNotFoundException("modelo de caja fuerte no encontrado");
        }
        ModeloCajaFuerteEntity existing = modeloOptional.get();
        if (modelo.getDescripcion() != null) {
            existing.setDescripcion(modelo.getDescripcion());
        }
        if (modelo.getCapacidad() != null) {
            existing.setCapacidad(modelo.getCapacidad());
        }
        if (modelo.getPeso() != null) {
            existing.setPeso(modelo.getPeso());
        }
        if (modelo.getAlto() != null) {
            existing.setAlto(modelo.getAlto());
        }
        if (modelo.getAncho() != null) {
            existing.setAncho(modelo.getAncho());
        }
        return modeloCajaFuerteRepository.save(existing);
    }

    @Transactional
    public void deleteModeloCajaFuerte(String referencia) throws EntityNotFoundException {
        if (modeloCajaFuerteRepository.findById(referencia).isEmpty()) {
            throw new EntityNotFoundException("modelo de caja fuerte no encontrado");
        }
        modeloCajaFuerteRepository.deleteById(referencia);
    }

    @Transactional(readOnly = true)
    public List<ModeloCajaFuerteEntity> buscar(String referencia, String descripcion) {
        String normalizada = textoUtils.normalizar(referencia);
        String normalizadaD = textoUtils.normalizar(descripcion);

        String patron = "%" + (normalizada == null ? "" : normalizada.toLowerCase()) + "%";
        String patronD = "%" + (normalizadaD == null ? "" : normalizadaD.toLowerCase()) + "%";
        return modeloCajaFuerteRepository.buscar(patron, patronD);
    }
}
