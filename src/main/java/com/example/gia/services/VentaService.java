package com.example.gia.services;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gia.entities.CajaFuerteEntity;
import com.example.gia.entities.ClienteEntity;
import com.example.gia.entities.VentaEntity;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.CajaFuerteRepository;
import com.example.gia.repositories.ClienteRepository;
import com.example.gia.repositories.VentaRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class VentaService {
    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private CajaFuerteRepository cajaFuerteRepository;

    private TextoUtils textoUtils = new TextoUtils();

    @Transactional
    public VentaEntity createVenta(VentaEntity venta) throws IllegalOperationException, EntityNotFoundException {
        log.info("Iniciando creacion de venta");
        if (venta == null || venta.getFecha() == null || venta.getCliente() == null
                || venta.getCajasFuertes() == null || venta.getCajasFuertes().isEmpty()) {
            throw new IllegalOperationException("La fecha, el cliente y al menos una caja fuerte son obligatorios");
        }

        venta.setCliente(resolverCliente(venta.getCliente()));
        venta.setCajasFuertes(resolverCajasFuertes(venta.getCajasFuertes()));
        return ventaRepository.save(venta);
    }

    @Transactional
    public VentaEntity updateVenta(Long id, VentaEntity venta)
            throws EntityNotFoundException {
        Optional<VentaEntity> ventaOptional = ventaRepository.findById(id);
        if (ventaOptional.isEmpty()) {
            throw new EntityNotFoundException("venta no encontrada");
        }

        VentaEntity existing = ventaOptional.get();
        if (venta.getFecha() != null) {
            existing.setFecha(venta.getFecha());
        }
        if (venta.getObservaciones() != null) {
            existing.setObservaciones(venta.getObservaciones());
        }
        if (venta.getCliente() != null) {
            existing.setCliente(resolverCliente(venta.getCliente()));
        }
        if (venta.getCajasFuertes() != null) {
            existing.setCajasFuertes(resolverCajasFuertes(venta.getCajasFuertes()));
        }
        return ventaRepository.save(existing);
    }

    @Transactional
    public void deleteVenta(Long id) throws EntityNotFoundException {
        if (ventaRepository.findById(id).isEmpty()) {
            throw new EntityNotFoundException("venta no encontrada");
        }
        ventaRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<VentaEntity> getByFecha(LocalDate fecha) throws EntityNotFoundException {
        List<VentaEntity> ventas = ventaRepository.findByFecha(fecha);
        if (ventas.isEmpty()) {
            throw new EntityNotFoundException("no se encuentran ventas en esa fecha");
        }
        return ventas;
    }

    @Transactional(readOnly = true)
    public List<VentaEntity> getAll() throws EntityNotFoundException {
        List<VentaEntity> ventas = ventaRepository.findAll();
        if (ventas.isEmpty()) {
            throw new EntityNotFoundException("no hay ventas registradas");
        }
        return ventas;
    }

    @Transactional(readOnly = true)
    public List<VentaEntity> buscar(String cliente, String serial) {
        String clienteNormalizado = textoUtils.normalizar(cliente);
        String patronCliente = "%" + (clienteNormalizado == null ? "" : clienteNormalizado.toLowerCase()) + "%";

        String serialNormalizado = textoUtils.normalizar(serial);
        String patronSerial = "%" + (serialNormalizado == null ? "" : serialNormalizado.toLowerCase()) + "%";

        return ventaRepository.buscar(patronCliente, patronSerial);
    }

    private ClienteEntity resolverCliente(ClienteEntity cliente) throws EntityNotFoundException {
        if (cliente.getIdentificacion() == null || cliente.getIdentificacion().isBlank()) {
            throw new EntityNotFoundException("cliente no encontrado");
        }
        ClienteEntity clienteExistente = clienteRepository.findByIdentificacion(cliente.getIdentificacion());
        if (clienteExistente == null) {
            throw new EntityNotFoundException("cliente no encontrado");
        }
        return clienteExistente;
    }

    private List<CajaFuerteEntity> resolverCajasFuertes(List<CajaFuerteEntity> cajasFuertes)
            throws EntityNotFoundException {
        List<CajaFuerteEntity> cajasExistentes = new ArrayList<>();
        for (CajaFuerteEntity cajaFuerte : cajasFuertes) {
            if (cajaFuerte == null || cajaFuerte.getSerial() == null || cajaFuerte.getSerial().isBlank()) {
                throw new EntityNotFoundException("caja fuerte no encontrada");
            }
            Optional<CajaFuerteEntity> cajaExistente = cajaFuerteRepository.findBySerial(cajaFuerte.getSerial());
            if (cajaExistente.isEmpty()) {
                throw new EntityNotFoundException("caja fuerte no encontrada");
            }
            cajasExistentes.add(cajaExistente.get());
        }
        return cajasExistentes;
    }
}
