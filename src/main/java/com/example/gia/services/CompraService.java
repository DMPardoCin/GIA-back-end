package com.example.gia.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gia.entities.CompraEntity;
import com.example.gia.entities.EstadoSolicitudCompra;
import com.example.gia.entities.SolicitudCompraEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.CompraRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CompraService {
    @Autowired
    private CompraRepository compraRepository;

    private TextoUtils textoUtils = new TextoUtils();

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
    public List<CompraEntity> getByFecha(LocalDate fecha) throws EntityNotFoundException {
        List<CompraEntity> compras = compraRepository.findByFecha(fecha);
        if (compras.isEmpty()) {
            throw new EntityNotFoundException("no se encunetran compras en esa fecha");
        }
        return compras;
    }

    @Transactional
    public List<CompraEntity> getAll() throws EntityNotFoundException {
        List<CompraEntity> compras = compraRepository.findAll();
        if (compras.isEmpty()) {
            throw new EntityNotFoundException("no hay compras registradas");

        }
        return compras;
    }

    @Transactional(readOnly = true)
    public List<CompraEntity> buscar(String proveedor, String nombreArticulo) {
        String normalizada = textoUtils.normalizar(proveedor);
        String patron = "%" + (normalizada == null ? "" : normalizada.toLowerCase()) + "%";

        String normalizadaN = textoUtils.normalizar(nombreArticulo);
        String patronN = "%" + (normalizadaN == null ? "" : normalizadaN.toLowerCase()) + "%";
        return compraRepository.buscar(patron, patronN);
        
    }

}
