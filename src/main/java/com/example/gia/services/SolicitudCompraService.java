package com.example.gia.services;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gia.entities.DetalleSolicitudCompraEntity;
import com.example.gia.entities.EstadoSolicitudCompra;
import com.example.gia.entities.SolicitudCompraEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.DetalleSolicitudCompraRepository;
import com.example.gia.repositories.SolicitudCompraRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SolicitudCompraService {
    @Autowired
    private SolicitudCompraRepository solicitudCompraRepository;

    @Autowired
    private DetalleSolicitudCompraRepository detalleSolicitudCompraRepository;

    private TextoUtils textoUtils = new TextoUtils();

    /*
     * Crea la solicitud junto con sus detalles (articulos). Los articulos son
     * texto libre, por lo que pueden no estar registrados como herramienta o
     * material. Toda solicitud nueva queda en estado pendiente.
     */
    @Transactional
    public SolicitudCompraEntity createSolicitudCompra(SolicitudCompraEntity solicitud)
            throws IllegalOperationException {
        log.info("Iniciando creacion de solicitud de compra");
        if (solicitud == null || solicitud.getFecha() == null) {
            throw new IllegalOperationException("La fecha de solicitud es obligatoria");
        }

        List<DetalleSolicitudCompraEntity> detalles = solicitud.getDetalles();
        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalOperationException("La solicitud debe tener al menos un articulo");
        }
        for (DetalleSolicitudCompraEntity detalle : detalles) {
            validarDetalle(detalle);
        }

        solicitud.setId(null);
        solicitud.setEstado(EstadoSolicitudCompra.PENDIETNE);
        solicitud.setDetalles(new ArrayList<>());
        SolicitudCompraEntity guardada = solicitudCompraRepository.save(solicitud);

        for (DetalleSolicitudCompraEntity detalle : detalles) {
            detalle.setId(null);
            detalle.setNombreArticulo(detalle.getNombreArticulo().trim());
            detalle.setSolicitudCompra(guardada);
            guardada.getDetalles().add(detalleSolicitudCompraRepository.save(detalle));
        }

        log.info("Termina creacion de solicitud de compra con {} articulos", guardada.getDetalles().size());
        return guardada;
    }

    private void validarDetalle(DetalleSolicitudCompraEntity detalle) throws IllegalOperationException {
        if (detalle == null || TextoUtils.normalizar(detalle.getNombreArticulo()) == null) {
            throw new IllegalOperationException("El nombre del articulo es obligatorio");
        }
        if (detalle.getTipo() == null) {
            throw new IllegalOperationException("El tipo del articulo es obligatorio");
        }
        if (detalle.getCantidad() == null || detalle.getCantidad() <= 0) {
            throw new IllegalOperationException("La cantidad del articulo debe ser mayor a cero");
        }
    }

    @Transactional
    public SolicitudCompraEntity updateSolicitudCompra(Long id, SolicitudCompraEntity solicitud)
            throws EntityNotFoundException {
        Optional<SolicitudCompraEntity> solicitudOptional = solicitudCompraRepository.findById(id);
        if (solicitudOptional.isEmpty()) {
            throw new EntityNotFoundException("solicitud de compra no encontrada");
        }
        SolicitudCompraEntity existing = solicitudOptional.get();
        if (solicitud.getFecha() != null) {
            existing.setFecha(solicitud.getFecha());
        }
        return solicitudCompraRepository.save(existing);
    }

    @Transactional
    public void deleteSolicitudCompra(Long id) throws EntityNotFoundException {
        if (solicitudCompraRepository.findById(id).isEmpty()) {
            throw new EntityNotFoundException("solicitud de compra no encontrada");
        }
        solicitudCompraRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<SolicitudCompraEntity> buscar(LocalDate fecha) {
        return fecha == null ? solicitudCompraRepository.findAll() : solicitudCompraRepository.findByFecha(fecha);
    }

    @Transactional(readOnly = true)
    public List<SolicitudCompraEntity> buscar(EstadoSolicitudCompra estado, String nombreArticulo) {

        String normalizada= textoUtils.normalizar(nombreArticulo);
        String patron = "%" + (normalizada == null ? "" : normalizada.toLowerCase()) + "%";
        return solicitudCompraRepository.buscar(estado, patron);
    }
}
