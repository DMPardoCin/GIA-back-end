package com.example.gia.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gia.entities.EmpleadoEntity;
import com.example.gia.entities.HerramientaEntity;
import com.example.gia.entities.PrestamoHerramientaEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.EmpleadoRepository;
import com.example.gia.repositories.HerramientaRepository;
import com.example.gia.repositories.PrestamoHerramientaRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class PrestamoHerramientaService {
    @Autowired
    private PrestamoHerramientaRepository prestamoHerramientaRepository;

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private HerramientaRepository herramientaRepository;

    private TextoUtils textoUtils = new TextoUtils();

    /*
     * RN04: una herramienta no se consume, se presta y debe devolverse. El
     * prestamo no descuenta del inventario; solo se permite si quedan unidades
     * libres (cantidad en inventario menos prestamos abiertos).
     */
    @Transactional
    public PrestamoHerramientaEntity createPrestamoHerramienta(PrestamoHerramientaEntity prestamo)
            throws IllegalOperationException {
        log.info("Iniciando creacion de prestamo de herramienta");
        if (prestamo == null || prestamo.getFechaPrestamo() == null
                || prestamo.getEmpleado() == null || prestamo.getHerramienta() == null) {
            throw new IllegalOperationException("Fecha, empleado y herramienta son obligatorios");
        }
        EmpleadoEntity empleado = buscarEmpleado(prestamo.getEmpleado());
        HerramientaEntity herramienta = buscarHerramienta(prestamo.getHerramienta());
        validarDisponibilidad(herramienta);

        prestamo.setId(null);
        prestamo.setFechaDevolucion(null); // un prestamo nuevo siempre queda abierto
        prestamo.setEmpleado(empleado);
        prestamo.setHerramienta(herramienta);
        return prestamoHerramientaRepository.save(prestamo);
    }

    /*
     * RN04: registra la devolucion de la herramienta al almacen. Si no se envia
     * fecha se usa la fecha actual.
     */
    @Transactional
    public PrestamoHerramientaEntity devolverHerramienta(Long id, LocalDate fechaDevolucion)
            throws EntityNotFoundException, IllegalOperationException {
        PrestamoHerramientaEntity existing = prestamoHerramientaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("prestamo de herramienta no encontrado"));
        if (existing.getFechaDevolucion() != null) {
            throw new IllegalOperationException("La herramienta de este prestamo ya fue devuelta");
        }
        LocalDate fecha = fechaDevolucion == null ? LocalDate.now() : fechaDevolucion;
        validarFechaDevolucion(existing.getFechaPrestamo(), fecha);
        existing.setFechaDevolucion(fecha);
        log.info("Devolucion de la herramienta {} del prestamo {}", existing.getHerramienta().getNombre(), id);
        return prestamoHerramientaRepository.save(existing);
    }

    @Transactional
    public PrestamoHerramientaEntity updatePrestamoHerramienta(Long id, PrestamoHerramientaEntity prestamo)
            throws EntityNotFoundException, IllegalOperationException {
        Optional<PrestamoHerramientaEntity> prestamoOptional = prestamoHerramientaRepository.findById(id);
        if (prestamoOptional.isEmpty()) {
            throw new EntityNotFoundException("prestamo de herramienta no encontrado");
        }
        PrestamoHerramientaEntity existing = prestamoOptional.get();
        if (prestamo.getFechaPrestamo() != null) {
            existing.setFechaPrestamo(prestamo.getFechaPrestamo());
        }
        if (prestamo.getFechaDevolucion() != null) {
            existing.setFechaDevolucion(prestamo.getFechaDevolucion());
        }
        if (existing.getFechaDevolucion() != null) {
            validarFechaDevolucion(existing.getFechaPrestamo(), existing.getFechaDevolucion());
        }
        if (prestamo.getObservaciones() != null) {
            existing.setObservaciones(prestamo.getObservaciones());
        }
        if (prestamo.getEmpleado() != null && prestamo.getEmpleado().getId() != null) {
            existing.setEmpleado(buscarEmpleado(prestamo.getEmpleado()));
        }
        if (prestamo.getHerramienta() != null && prestamo.getHerramienta().getId() != null
                && !prestamo.getHerramienta().getId().equals(existing.getHerramienta().getId())) {
            HerramientaEntity herramienta = buscarHerramienta(prestamo.getHerramienta());
            if (existing.getFechaDevolucion() == null) {
                validarDisponibilidad(herramienta);
            }
            existing.setHerramienta(herramienta);
        }
        return prestamoHerramientaRepository.save(existing);
    }

    // Unidades de la herramienta que no estan prestadas
    @Transactional(readOnly = true)
    public int getDisponibles(HerramientaEntity herramienta) {
        int total = herramienta.getCantidad() == null ? 0 : herramienta.getCantidad();
        long prestadas = prestamoHerramientaRepository.countByHerramientaIdAndFechaDevolucionIsNull(herramienta.getId());
        return (int) (total - prestadas);
    }

    private void validarDisponibilidad(HerramientaEntity herramienta) throws IllegalOperationException {
        if (getDisponibles(herramienta) <= 0) {
            throw new IllegalOperationException(
                    "No hay unidades disponibles de la herramienta '" + herramienta.getNombre()
                            + "'; todas estan prestadas");
        }
    }

    private void validarFechaDevolucion(LocalDate fechaPrestamo, LocalDate fechaDevolucion)
            throws IllegalOperationException {
        if (fechaPrestamo != null && fechaDevolucion.isBefore(fechaPrestamo)) {
            throw new IllegalOperationException("La fecha de devolucion no puede ser anterior a la del prestamo");
        }
    }

    private EmpleadoEntity buscarEmpleado(EmpleadoEntity empleado) throws IllegalOperationException {
        if (empleado.getId() == null) {
            throw new IllegalOperationException("El empleado es obligatorio");
        }
        return empleadoRepository.findById(empleado.getId())
                .orElseThrow(() -> new IllegalOperationException("El empleado no existe"));
    }

    private HerramientaEntity buscarHerramienta(HerramientaEntity herramienta) throws IllegalOperationException {
        if (herramienta.getId() == null) {
            throw new IllegalOperationException("La herramienta es obligatoria");
        }
        return herramientaRepository.findById(herramienta.getId())
                .orElseThrow(() -> new IllegalOperationException("La herramienta no existe"));
    }

    @Transactional
    public void deletePrestamoHerramienta(Long id) throws EntityNotFoundException {
        if (prestamoHerramientaRepository.findById(id).isEmpty()) {
            throw new EntityNotFoundException("prestamo de herramienta no encontrado");
        }
        prestamoHerramientaRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<PrestamoHerramientaEntity> getByFechaPrestamo(LocalDate fecha) {
        return prestamoHerramientaRepository.findByFechaPrestamo(fecha);
    }

    @Transactional(readOnly = true)
    public List<PrestamoHerramientaEntity> getByEmpleadoId(Long empleadoId) {
        return prestamoHerramientaRepository.findByEmpleadoId(empleadoId);
    }

    @Transactional(readOnly = true)
    public List<PrestamoHerramientaEntity> getByHerramientaId(Long herramientaId) {
        return prestamoHerramientaRepository.findByHerramientaId(herramientaId);
    }

    @Transactional(readOnly = true)
    public List<PrestamoHerramientaEntity> buscar(String herramienta, String empleado) {
        String normalizada = textoUtils.normalizar(herramienta);
        String patron = "%" + (normalizada == null ? "" : normalizada.toLowerCase()) + "%";

        String normalizadaE = textoUtils.normalizar(empleado);
        String patronE = "%" + (normalizadaE == null ? "" : normalizadaE.toLowerCase()) + "%";
        return prestamoHerramientaRepository.buscar(patron, patronE);
    }
}
