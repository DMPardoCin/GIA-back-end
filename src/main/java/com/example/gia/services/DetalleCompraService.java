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
        if (detalle != null && detalle.getNombreArticulo() != null && !detalle.getNombreArticulo().isBlank()
                && detalle.getPrecio() != null && detalle.getCantidad() != null && detalle.getTipo() != null
                && detalle.getProveedor() != null && detalle.getCompra() != null) {
            return detalleCompraRepository.save(detalle);
        }
        throw new IllegalOperationException("Todos los campos obligatorios del detalle de compra deben estar llenos");
    }

    @Transactional
    public DetalleCompraEntity updateDetalleCompra(Long id, DetalleCompraEntity detalle)
            throws EntityNotFoundException {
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
        if (detalle.getProveedor() != null) {
            existing.setProveedor(detalle.getProveedor());
        }
        if (detalle.getCompra() != null) {
            existing.setCompra(detalle.getCompra());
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
    public List<DetalleCompraEntity> getByProveedor(Long proveedorId) throws EntityNotFoundException{
        Optional<DetalleCompraEntity> detalleCompra=detalleCompraRepository.findByProveedorId(proveedorId);
        if(detalleCompra.isEmpty()){
            throw new EntityNotFoundException("No se encuentra detalle de compra con ese id de proveedor");
        }
        return detalleCompra.get();
    }

    @Transactional(readOnly = true)
    public List<DetalleCompraEntity> getByNombreArticulo(String nombreArticulo) throws EntityNotFoundException{
       Optional<DetalleCompraEntity> detalleCompra=detalleCompraRepository.findByNombreArticulo(proveedorId);
        if(detalleCompra.isEmpty()){
            throw new EntityNotFoundException("No se encuentra detalle de compra con ese nombre de articulo");
        }
        return detalleCompra.get(); 
    }
}
