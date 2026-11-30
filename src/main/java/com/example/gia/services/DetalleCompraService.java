package com.example.gia.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gia.entities.DetalleCompraEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.DetalleCompraRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class DetalleCompraService {
    @Autowired
    private DetalleCompraRepository detalleCompraRepository;

    @Transactional
    public DetalleCompraEntity createDetalleCompra(DetalleCompraEntity detalle) throws IllegalOperationException {
        log.info("Iniciando creacion de detalle de compra");
        validarDetalle(detalle);
        if (detalle.getCompra() == null || detalle.getCompra().getId() == null) {
            throw new IllegalOperationException("El detalle debe pertenecer a una compra");
        }
        validarNoRepetido(detalle.getCompra().getId(), detalle, null);
        detalle.setId(null);
        detalle.setNombreArticulo(detalle.getNombreArticulo().trim());
        return detalleCompraRepository.save(detalle);
    }

    // Identifica un articulo dentro de una compra: mismo tipo y mismo nombre sin distinguir mayusculas
    public static String claveArticulo(DetalleCompraEntity detalle) {
        return detalle.getTipo() + "|" + detalle.getNombreArticulo().trim().toLowerCase();
    }

    /*
     * RN06: un mismo articulo no puede aparecer dos veces en la misma compra.
     * idExcluido permite ignorar el propio detalle cuando se actualiza.
     */
    private void validarNoRepetido(Long compraId, DetalleCompraEntity detalle, Long idExcluido)
            throws IllegalOperationException {
        String clave = claveArticulo(detalle);
        for (DetalleCompraEntity otro : detalleCompraRepository.findByCompraId(compraId)) {
            if (!otro.getId().equals(idExcluido) && claveArticulo(otro).equals(clave)) {
                throw new IllegalOperationException(
                        "El articulo '" + detalle.getNombreArticulo().trim() + "' ya esta en esta compra");
            }
        }
    }

    /*
     * Valida los datos de un articulo comprado. La cantidad debe ser entera porque
     * se suma al inventario, que maneja cantidades enteras.
     */
    public void validarDetalle(DetalleCompraEntity detalle) throws IllegalOperationException {
        if (detalle == null || TextoUtils.normalizar(detalle.getNombreArticulo()) == null) {
            throw new IllegalOperationException("El nombre del articulo es obligatorio");
        }
        if (detalle.getTipo() == null) {
            throw new IllegalOperationException("El tipo del articulo es obligatorio");
        }
        Double cantidad = detalle.getCantidad();
        if (cantidad == null || cantidad <= 0 || cantidad % 1 != 0) {
            throw new IllegalOperationException("La cantidad del articulo debe ser un numero entero mayor a cero");
        }
        if (detalle.getPrecio() == null || detalle.getPrecio() < 0) {
            throw new IllegalOperationException("El precio del articulo es obligatorio y no puede ser negativo");
        }
    }

    @Transactional
    public DetalleCompraEntity updateDetalleCompra(Long id, DetalleCompraEntity detalle)
            throws EntityNotFoundException, IllegalOperationException {
        Optional<DetalleCompraEntity> detalleOptional = detalleCompraRepository.findById(id);
        if (detalleOptional.isEmpty()) {
            throw new EntityNotFoundException("detalle de compra no encontrado");
        }
        DetalleCompraEntity existing = detalleOptional.get();
        if (detalle.getPrecio() != null) {
            existing.setPrecio(detalle.getPrecio());
        }
        if (detalle.getNombreArticulo() != null) {
            existing.setNombreArticulo(detalle.getNombreArticulo());
        }
        if (detalle.getCantidad() != null) {
            existing.setCantidad(detalle.getCantidad());
        }
        if (detalle.getTipo() != null) {
            existing.setTipo(detalle.getTipo());
        }
        if (detalle.getCompra() != null && detalle.getCompra().getId() != null) {
            existing.setCompra(detalle.getCompra());
        }
        // RN07 y RN06 tambien aplican al editar: se valida el detalle ya combinado
        validarDetalle(existing);
        existing.setNombreArticulo(existing.getNombreArticulo().trim());
        if (existing.getCompra() != null) {
            validarNoRepetido(existing.getCompra().getId(), existing, existing.getId());
        }
        return detalleCompraRepository.save(existing);
    }

    @Transactional
    public void deleteDetalleCompra(Long id) throws EntityNotFoundException {
        if (detalleCompraRepository.findById(id).isEmpty()) {
            throw new EntityNotFoundException("detalle de compra no encontrado");
        }
        detalleCompraRepository.deleteById(id);
    }


    @Transactional(readOnly = true)
    public List<DetalleCompraEntity> getByNombreArticulo(String nombreArticulo) throws EntityNotFoundException {
        List<DetalleCompraEntity> detalles = detalleCompraRepository.findByNombreArticulo(nombreArticulo);
        if (detalles.isEmpty()) {
            throw new EntityNotFoundException("No se encuentra detalle de compra con ese nombre de articulo");
        }
        return detalles;
    }
}
