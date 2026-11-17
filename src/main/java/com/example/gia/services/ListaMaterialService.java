package com.example.gia.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gia.entities.ListaMaterialEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.ListaMaterialRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ListaMaterialService {
    @Autowired
    private ListaMaterialRepository listaMaterialRepository;

    @Transactional
    public ListaMaterialEntity createListaMaterial(ListaMaterialEntity lista) throws IllegalOperationException {
        log.info("Iniciando creacion de lista de material");
        if (lista != null && lista.getCantidad() != null
                && lista.getModelo() != null && lista.getMaterial() != null) {
            return listaMaterialRepository.save(lista);
        }
        throw new IllegalOperationException("Modelo, material y cantidad son obligatorios");
    }

    @Transactional
    public ListaMaterialEntity updateListaMaterial(Long id, ListaMaterialEntity lista) throws EntityNotFoundException {
        Optional<ListaMaterialEntity> listaOptional = listaMaterialRepository.findById(id);
        if (listaOptional.isEmpty()) {
            throw new EntityNotFoundException("lista de material no encontrada");
        }
        ListaMaterialEntity existing = listaOptional.get();
        if (lista.getCantidad() != null) {
            existing.setCantidad(lista.getCantidad());
        }
        if (lista.getModelo() != null) {
            existing.setModelo(lista.getModelo());
        }
        if (lista.getMaterial() != null) {
            existing.setMaterial(lista.getMaterial());
        }
        return listaMaterialRepository.save(existing);
    }

    @Transactional
    public void deleteListaMaterial(Long id) throws EntityNotFoundException {
        if (listaMaterialRepository.findById(id).isEmpty()) {
            throw new EntityNotFoundException("lista de material no encontrada");
        }
        listaMaterialRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<ListaMaterialEntity> buscarPorModelo(String referencia) {
        return listaMaterialRepository.findByModeloReferencia(referencia);
    }

    @Transactional(readOnly = true)
    public List<ListaMaterialEntity> buscarPorMaterial(Long materialId) {
        return listaMaterialRepository.findByMaterialId(materialId);
    }
}
