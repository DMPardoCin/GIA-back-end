package com.example.gia.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gia.entities.CompraEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.CompraRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CompraService {
    @Autowired
    private CompraRepository compraRepository;

    @Transactional
    public CompraEntity createCompra(CompraEntity compra) throws IllegalOperationException {
        log.info("Iniciando creacion de compra");
        if (compra != null && compra.getFecha() != null
                && compra.getObervaciones() != null && !compra.getObervaciones().isBlank()) {
            return compraRepository.save(compra);
        }
        throw new IllegalOperationException("La fecha y las observaciones son obligatorias");
    }

    @Transactional
    public CompraEntity updateCompra(Long id, CompraEntity compra) throws EntityNotFoundException {
        Optional<CompraEntity> compraOptional = compraRepository.findById(id);
        if (compraOptional.isEmpty()) {
            throw new EntityNotFoundException("compra no encontrada");
        }
        CompraEntity existing = compraOptional.get();
        if (compra.getObervaciones() != null) {
            existing.setObervaciones(compra.getObervaciones());
        }
        if (compra.getFecha() != null) {
            existing.setFecha(compra.getFecha());
        }
        return compraRepository.save(existing);
    }

    @Transactional
    public void deleteCompra(Long id) throws EntityNotFoundException {
        if (compraRepository.findById(id).isEmpty()) {
            throw new EntityNotFoundException("compra no encontrada");
        }
        compraRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<CompraEntity> getByFecha(LocalDate fecha) {
        Optional<CompraEntity> compra=compraRepository.findByFecha(fecha);
        if(compra.isEmpty()){
            throw new EntityNotFoundException("no se encuentran compras en esa fecha")
        }
        return compra.get();
    }

    @Transactional
    public List<CompraEntity> getAll() throws EntityNotFoundException(){
        Optional<CompraEntity> compra=compraRepository.findAll();
        if(compra.isEmpty()){
            throw new EntityNotFoundException("no hay compras registradas");
        }
        return compra.get();
    }
}
