package com.example.gia.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.gia.entities.CajaFuerteEntity;
import com.example.gia.entities.CompraEntity;
import com.example.gia.entities.EstadoCajaFuerte;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.CajaFuerteRepository;
import org.springframework.transaction.annotation.Transactional;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CajaFuerteService {

    @Autowired
    private CajaFuerteRepository cajaFuerteRepository;

    private TextoUtils textoUtils = new TextoUtils();

    @Transactional
    public CajaFuerteEntity createCajaFuerte(CajaFuerteEntity cajaFuerte) throws IllegalOperationException {
        log.info("Iniciando creacion de caja fuerte");
        // recibe observaciones y precio por parametro
        if (cajaFuerte.getModelo() != null && cajaFuerte.getObservaciones() != null
                && !cajaFuerte.getObservaciones().isBlank() && cajaFuerte.getPrecio() != null) {
            // el formato del serial es CF-0000 este se asigna desde la base de datos
            EstadoCajaFuerte estado = EstadoCajaFuerte.EN_FABRICACION;
            cajaFuerte.setEstado(estado);
            return cajaFuerteRepository.save(cajaFuerte);
        } else {
            throw new IllegalOperationException("Todos los campos deben estar llenos");
        }

    }

    @Transactional
    public CajaFuerteEntity updateCajaFuerte(String serial, CajaFuerteEntity cajaFuerte)
            throws EntityNotFoundException {
        log.info("Iniciando proceso de actuaclizacion de caja fuerte");

        Optional<CajaFuerteEntity> cajaFuerteOptional = cajaFuerteRepository.findBySerial(serial);
        if (cajaFuerteOptional.isEmpty()) {
            throw new EntityNotFoundException("caja fuerte no encontrado");
        }

        CajaFuerteEntity existingCajaFuerte = cajaFuerteOptional.get();
        if (cajaFuerte.getPrecio() != null) {
            existingCajaFuerte.setPrecio(cajaFuerte.getPrecio());
        }
        if (cajaFuerte.getEstado() != null) {
            existingCajaFuerte.setEstado(cajaFuerte.getEstado());
        }
        if (cajaFuerte.getObservaciones() != null) {
            existingCajaFuerte.setObservaciones(cajaFuerte.getObservaciones());
        }
        if (cajaFuerte.getEmpleados() != null) {
            existingCajaFuerte.setEmpleados(cajaFuerte.getEmpleados());
        }

        log.info("termina proceso de actualizacion de la caja fuerte");
        return cajaFuerteRepository.save(existingCajaFuerte);
    }

    @Transactional
    public void deleteCajaFuerte(String serial) throws EntityNotFoundException {
        log.info("Inicia proceso de eliminacion de caja fuerte");
        Optional<CajaFuerteEntity> cajaFuerOptional = cajaFuerteRepository.findBySerial(serial);
        if (cajaFuerOptional.isEmpty()) {
            throw new EntityNotFoundException("caja fuerte no encontrada");
        }

        cajaFuerteRepository.deleteById(serial);
        log.info("Proceso de borrado terminado");
    }

    @Transactional
    public List<CajaFuerteEntity> getAll() throws EntityNotFoundException {
        List<CajaFuerteEntity> cajasFuertes = cajaFuerteRepository.findAll();
        if (cajasFuertes.isEmpty()) {
            throw new EntityNotFoundException("no hay cajas fuertes registradas");

        }
        return cajasFuertes;
    }

    @Transactional(readOnly = true)
    public List<CajaFuerteEntity> buscar(EstadoCajaFuerte estado, String referencia) {
        return buscar(estado, null, referencia, null);
    }

    @Transactional(readOnly = true)
    public List<CajaFuerteEntity> buscar(EstadoCajaFuerte estado, String serial,
            String referencia, String encargado) {

        String serialPatron = (serial == null || serial.isBlank())
                ? "%%"
                : "%" + serial.trim().toLowerCase() + "%";

        String referenciaPatron = (referencia == null || referencia.isBlank())
                ? "%%"
                : "%" + referencia.trim().toLowerCase() + "%";

        String encargadoTexto = (encargado == null || encargado.isBlank())
                ? ""
                : encargado.trim().toLowerCase();

        return cajaFuerteRepository.buscar(estado, serialPatron, referenciaPatron, encargadoTexto);
    }

}
