package com.example.gia.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gia.entities.EstadoSolicitudCompra;
import com.example.gia.entities.SolicitudCompraEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.SolicitudCompraRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SolicitudCompraService {
    @Autowired
    private SolicitudCompraRepository solicitudCompraRepository;

    private TextoUtils textoUtils = new TextoUtils();

    @Transactional
    public SolicitudCompraEntity createSolicitudCompra(SolicitudCompraEntity solicitud)
            throws IllegalOperationException {
        log.info("Iniciando creacion de solicitud de compra");
        if (solicitud != null && solicitud.getFecha() != null) {
            return solicitudCompraRepository.save(solicitud);
        }
        throw new IllegalOperationException("La fecha de solicitud es obligatoria");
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
