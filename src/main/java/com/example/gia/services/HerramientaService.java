package com.example.gia.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gia.entities.HerramientaEntity;
import com.example.gia.entities.MaterialEntity;
import com.example.gia.entities.TipoHerramienta;
import com.example.gia.entities.TipoMaterial;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.HerramientaRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class HerramientaService {
    @Autowired
    private HerramientaRepository herramientaRepository;

    private TextoUtils textoUtils = new TextoUtils();

    @Transactional
    public HerramientaEntity createHerramienta(HerramientaEntity herramienta) throws IllegalOperationException {
        log.info("Iniciando creacion de herramienta");
        if (herramienta != null && herramienta.getNombre() != null && !herramienta.getNombre().isBlank()
                && herramienta.getTipo() != null && herramienta.getCantidad() > 0) {
            return herramientaRepository.save(herramienta);
        }
        throw new IllegalOperationException("Nombre, tipo y cantidad de herramienta son obligatorios");
    }

    @Transactional
    public HerramientaEntity updateHerramienta(Long id, HerramientaEntity herramienta)
            throws EntityNotFoundException {
        Optional<HerramientaEntity> herramientaOptional = herramientaRepository.findById(id);
        if (herramientaOptional.isEmpty()) {
            throw new EntityNotFoundException("herramienta no encontrada");
        }
        HerramientaEntity existing = herramientaOptional.get();
        if (herramienta.getCantidad() != 0) {
            existing.setCantidad(herramienta.getCantidad());
        }
        if (herramienta.getNombre() != null) {
            existing.setNombre(herramienta.getNombre());
        }
        if (herramienta.getTipo() != null) {
            existing.setTipo(herramienta.getTipo());
        }
        return herramientaRepository.save(existing);
    }

    @Transactional
    public void deleteHerramienta(Long id) throws EntityNotFoundException {
        if (herramientaRepository.findById(id).isEmpty()) {
            throw new EntityNotFoundException("herramienta no encontrada");
        }
        herramientaRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public HerramientaEntity getByNombre (String nombre) throws EntityNotFoundException{
        HerramientaEntity herramienta=herramientaRepository.findByNombre(nombre);
        return herramienta;
    }

    @Transactional(readOnly = true)
    public List<HerramientaEntity> getByTipo(TipoHerramienta tipo) throws EntityNotFoundException{
        List<HerramientaEntity> herramientas=herramientaRepository.findByTipo(tipo);
        if(herramientas.isEmpty()){
            throw new EntityNotFoundException("no hay herramientas de ese tipo registradas");
        }
        return herramientas;
    }

    @Transactional(readOnly = true)
    public List<HerramientaEntity> buscar(TipoHerramienta tipo, String nombre) {
        String normalizada = textoUtils.normalizar(nombre);
        String patron = "%" + (normalizada == null ? "" : normalizada.toLowerCase()) + "%";
        return herramientaRepository.buscar(tipo, nombre);
    }
}
