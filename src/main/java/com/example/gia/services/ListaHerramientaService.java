package com.example.gia.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gia.entities.ListaHerramientaEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.ListaHerramientaRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ListaHerramientaService {
    @Autowired
    private ListaHerramientaRepository listaHerramientaRepository;

    @Transactional
    public ListaHerramientaEntity createListaHerramienta(ListaHerramientaEntity lista)
            throws IllegalOperationException {
        log.info("Iniciando creacion de lista de herramienta");
        if (lista != null && lista.getCantidad() != null
                && lista.getModelo() != null && lista.getHerramienta() != null) {
            return listaHerramientaRepository.save(lista);
        }
        throw new IllegalOperationException("Modelo, herramienta y cantidad son obligatorios");
    }

    @Transactional
    public ListaHerramientaEntity updateListaHerramienta(Long id, ListaHerramientaEntity lista)
            throws EntityNotFoundException {
        Optional<ListaHerramientaEntity> listaOptional = listaHerramientaRepository.findById(id);
        if (listaOptional.isEmpty()) {
            throw new EntityNotFoundException("lista de herramienta no encontrada");
        }
        ListaHerramientaEntity existing = listaOptional.get();
        if (lista.getCantidad() != null) {
            existing.setCantidad(lista.getCantidad());
        }
        if (lista.getModelo() != null) {
            existing.setModelo(lista.getModelo());
        }
        if (lista.getHerramienta() != null) {
            existing.setHerramienta(lista.getHerramienta());
        }
        return listaHerramientaRepository.save(existing);
    }

    @Transactional
    public void deleteListaHerramienta(Long id) throws EntityNotFoundException {
        if (listaHerramientaRepository.findById(id).isEmpty()) {
            throw new EntityNotFoundException("lista de herramienta no encontrada");
        }
        listaHerramientaRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<ListaHerramientaEntity> getByModeloReferencia(String referencia) throws EntityNotFoundException{
        List<ListaHerramientaEntity> listaHerramientas=listaHerramientaRepository.findByModeloReferencia(referencia);
        if(listaHerramientas.isEmpty()){
            throw new EntityNotFoundException("no hay lista de herramientas para esa referencia");
        }
        return listaHerramientas;
    }

    @Transactional(readOnly = true)
    public List<ListaHerramientaEntity> getByHerramientaId(Long herramientaId) throws EntityNotFoundException{
        List<ListaHerramientaEntity> listaHerramientas=listaHerramientaRepository.findByHerramientaId(herramientaId);
        if(listaHerramientas.isEmpty()){
            throw new EntityNotFoundException("no se encuentran lista de herramientas para ese id de herramienta");
        }
        return listaHerramientas;
    }
}
