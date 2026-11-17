package com.example.gia.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gia.entities.DetalleSolicitudCompraEntity;
import com.example.gia.entities.TipoArticulo;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.DetalleSolicitudCompraRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class DetalleSolicitudCompraService {
    @Autowired
    private DetalleSolicitudCompraRepository detalleSolicitudCompraRepository;

    @Transactional
    public DetalleSolicitudCompraEntity createDetalleSolicitudCompra(DetalleSolicitudCompraEntity detalle)
            throws IllegalOperationException {
        log.info("Iniciando creacion de detalle de solicitud de compra");
        if (detalle != null && detalle.getNombreArticulo() != null && !detalle.getNombreArticulo().isBlank()
                && detalle.getCantidad() != null && detalle.getTipo() != null
                && detalle.getSolicitudCompra() != null) {
            return detalleSolicitudCompraRepository.save(detalle);
        }
        throw new IllegalOperationException(
                "Todos los campos obligatorios del detalle de solicitud deben estar llenos");
    }

    @Transactional
    public DetalleSolicitudCompraEntity updateDetalleSolicitudCompra(Long id, DetalleSolicitudCompraEntity detalle)
            throws EntityNotFoundException {
        Optional<DetalleSolicitudCompraEntity> detalleOptional = detalleSolicitudCompraRepository.findById(id);
        if (detalleOptional.isEmpty()) {
            throw new EntityNotFoundException("detalle de solicitud no encontrado");
        }
        DetalleSolicitudCompraEntity existing = detalleOptional.get();
        if (detalle.getNombreArticulo() != null) {
            existing.setNombreArticulo(detalle.getNombreArticulo());
        }
        if (detalle.getCantidad() != null) {
            existing.setCantidad(detalle.getCantidad());
        }
        if (detalle.getTipo() != null) {
            existing.setTipo(detalle.getTipo());
        }
        if (detalle.getSolicitudCompra() != null) {
            existing.setSolicitudCompra(detalle.getSolicitudCompra());
        }
        return detalleSolicitudCompraRepository.save(existing);
    }

    @Transactional
    public void deleteDetalleSolicitudCompra(Long id) throws EntityNotFoundException {
        if (detalleSolicitudCompraRepository.findById(id).isEmpty()) {
            throw new EntityNotFoundException("detalle de solicitud no encontrado");
        }
        detalleSolicitudCompraRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<DetalleSolicitudCompraEntity> buscarPorTipo(TipoArticulo tipo) {
        return detalleSolicitudCompraRepository.findByTipo(tipo);
    }

    @Transactional(readOnly = true)
    public List<DetalleSolicitudCompraEntity> buscarPorNombre(String nombre) {
        return detalleSolicitudCompraRepository.findByNombre(nombre);
    }
}
