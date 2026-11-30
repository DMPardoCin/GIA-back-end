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
import com.example.gia.entities.ModeloCajaFuerteEntity;
import com.example.gia.repositories.CajaFuerteRepository;
import com.example.gia.repositories.ModeloCajaFuerteRepository;
import org.springframework.transaction.annotation.Transactional;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CajaFuerteService {

    @Autowired
    private CajaFuerteRepository cajaFuerteRepository;

    @Autowired
    private ModeloCajaFuerteRepository modeloCajaFuerteRepository;

    private TextoUtils textoUtils = new TextoUtils();

    /*
     * RN08: toda caja fuerte pertenece a un modelo existente y se identifica con
     * un serial unico (formato CF-0000, lo asigna la base de datos).
     * RN09: toda caja nueva inicia en produccion.
     */
    @Transactional
    public CajaFuerteEntity createCajaFuerte(CajaFuerteEntity cajaFuerte) throws IllegalOperationException {
        log.info("Iniciando creacion de caja fuerte");
        // recibe observaciones y precio por parametro
        if (cajaFuerte.getModelo() != null && cajaFuerte.getObservaciones() != null
                && !cajaFuerte.getObservaciones().isBlank() && cajaFuerte.getPrecio() != null) {
            String referencia = cajaFuerte.getModelo().getReferencia();
            if (referencia == null || referencia.isBlank()) {
                throw new IllegalOperationException("El modelo de la caja fuerte es obligatorio");
            }
            ModeloCajaFuerteEntity modelo = modeloCajaFuerteRepository.findById(referencia.trim())
                    .orElseThrow(() -> new IllegalOperationException("El modelo " + referencia + " no existe"));
            cajaFuerte.setModelo(modelo);
            cajaFuerte.setSerial(null); // el serial siempre lo genera la base de datos
            cajaFuerte.setEstado(EstadoCajaFuerte.EN_FABRICACION);
            return cajaFuerteRepository.save(cajaFuerte);
        } else {
            throw new IllegalOperationException("Todos los campos deben estar llenos");
        }

    }

    @Transactional
    public CajaFuerteEntity updateCajaFuerte(String serial, CajaFuerteEntity cajaFuerte)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Iniciando proceso de actuaclizacion de caja fuerte");

        Optional<CajaFuerteEntity> cajaFuerteOptional = cajaFuerteRepository.findBySerial(serial);
        if (cajaFuerteOptional.isEmpty()) {
            throw new EntityNotFoundException("caja fuerte no encontrado");
        }

        CajaFuerteEntity existingCajaFuerte = cajaFuerteOptional.get();
        if (cajaFuerte.getPrecio() != null) {
            existingCajaFuerte.setPrecio(cajaFuerte.getPrecio());
        }
        if (cajaFuerte.getEstado() != null && cajaFuerte.getEstado() != existingCajaFuerte.getEstado()) {
            validarCambioEstado(existingCajaFuerte, cajaFuerte.getEstado());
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

    /*
     * RN09/RN11: el estado VENDIDA solo lo asigna el registro de una venta, y una
     * caja vendida no cambia de estado (para revertirlo se elimina o edita la venta).
     */
    private void validarCambioEstado(CajaFuerteEntity caja, EstadoCajaFuerte nuevo) throws IllegalOperationException {
        if (nuevo == EstadoCajaFuerte.VENDIDA) {
            throw new IllegalOperationException("Una caja fuerte solo pasa a VENDIDA al registrar una venta");
        }
        if (caja.getEstado() == EstadoCajaFuerte.VENDIDA) {
            throw new IllegalOperationException("La caja fuerte " + caja.getSerial() + " ya fue vendida");
        }
    }

    @Transactional
    public void deleteCajaFuerte(String serial) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de eliminacion de caja fuerte");
        Optional<CajaFuerteEntity> cajaFuerOptional = cajaFuerteRepository.findBySerial(serial);
        if (cajaFuerOptional.isEmpty()) {
            throw new EntityNotFoundException("caja fuerte no encontrada");
        }
        if (cajaFuerOptional.get().getEstado() == EstadoCajaFuerte.VENDIDA) {
            throw new IllegalOperationException("No se puede eliminar una caja fuerte vendida");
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
