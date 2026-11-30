package com.example.gia.services;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gia.entities.CompraEntity;
import com.example.gia.entities.DetalleCompraEntity;
import com.example.gia.entities.EstadoSolicitudCompra;
import com.example.gia.entities.HerramientaEntity;
import com.example.gia.entities.MaterialEntity;
import com.example.gia.entities.ProveedorEntity;
import com.example.gia.entities.SolicitudCompraEntity;
import com.example.gia.entities.TipoArticulo;
import com.example.gia.entities.TipoHerramienta;
import com.example.gia.entities.TipoMaterial;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.CompraRepository;
import com.example.gia.repositories.DetalleCompraRepository;
import com.example.gia.repositories.HerramientaRepository;
import com.example.gia.repositories.MaterialRepository;
import com.example.gia.repositories.ProveedorRepository;
import com.example.gia.repositories.SolicitudCompraRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CompraService {
    @Autowired
    private CompraRepository compraRepository;

    @Autowired
    private DetalleCompraRepository detalleCompraRepository;

    @Autowired
    private DetalleCompraService detalleCompraService;

    @Autowired
    private ProveedorRepository proveedorRepository;

    @Autowired
    private SolicitudCompraRepository solicitudCompraRepository;

    @Autowired
    private HerramientaRepository herramientaRepository;

    @Autowired
    private MaterialRepository materialRepository;

    private TextoUtils textoUtils = new TextoUtils();

    /*
     * Registra una compra a partir de una solicitud pendiente: guarda la compra y
     * sus articulos, marca la solicitud como comprada y suma cada articulo al
     * inventario (herramientas o materiales). Si el articulo no existe en el
     * inventario se registra como nuevo.
     */
    @Transactional
    public CompraEntity createCompra(CompraEntity compra) throws IllegalOperationException {
        log.info("Iniciando creacion de compra");
        if (compra == null || compra.getFecha() == null) {
            throw new IllegalOperationException("La fecha de compra es obligatoria");
        }

        if (compra.getProveedor() == null || compra.getProveedor().getId() == null) {
            throw new IllegalOperationException("El proveedor es obligatorio");
        }
        ProveedorEntity proveedor = proveedorRepository.findById(compra.getProveedor().getId())
                .orElseThrow(() -> new IllegalOperationException("El proveedor no existe"));

        List<SolicitudCompraEntity> solicitudes = new ArrayList<>();
        if (compra.getSolicitudes() == null || compra.getSolicitudes().isEmpty()) {
            throw new IllegalOperationException("La solicitud de compra es obligatoria");
        }
        for (SolicitudCompraEntity s : compra.getSolicitudes()) {
            if (s == null || s.getId() == null) {
                throw new IllegalOperationException("La solicitud de compra es obligatoria");
            }
            SolicitudCompraEntity solicitud = solicitudCompraRepository.findById(s.getId())
                    .orElseThrow(() -> new IllegalOperationException("La solicitud de compra no existe"));
            if (solicitud.getEstado() != EstadoSolicitudCompra.PENDIETNE) {
                throw new IllegalOperationException("La solicitud de compra " + solicitud.getId() + " no esta pendiente");
            }
            solicitudes.add(solicitud);
        }

        List<DetalleCompraEntity> detalles = compra.getDetalles();
        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalOperationException("La compra debe tener al menos un articulo");
        }
        // RN06: un mismo articulo no puede aparecer dos veces en la misma compra
        Set<String> articulos = new HashSet<>();
        for (DetalleCompraEntity detalle : detalles) {
            detalleCompraService.validarDetalle(detalle);
            if (!articulos.add(DetalleCompraService.claveArticulo(detalle))) {
                throw new IllegalOperationException(
                        "El articulo '" + detalle.getNombreArticulo().trim() + "' esta repetido en la compra");
            }
        }

        compra.setId(null);
        compra.setProveedor(proveedor);
        compra.setObervaciones(TextoUtils.normalizar(compra.getObervaciones()));
        compra.setDetalles(new ArrayList<>());
        compra.setSolicitudes(solicitudes);
        CompraEntity guardada = compraRepository.save(compra);

        for (SolicitudCompraEntity solicitud : solicitudes) {
            solicitud.setEstado(EstadoSolicitudCompra.COMPRADA);
        }

        for (DetalleCompraEntity detalle : detalles) {
            detalle.setId(null);
            detalle.setNombreArticulo(detalle.getNombreArticulo().trim());
            detalle.setCompra(guardada);
            guardada.getDetalles().add(detalleCompraRepository.save(detalle));
            sumarAlInventario(detalle);
        }

        log.info("Termina creacion de compra con {} articulos", guardada.getDetalles().size());
        return guardada;
    }

    /*
     * Suma la cantidad comprada al inventario. El articulo se busca por nombre sin
     * distinguir mayusculas; si no existe se crea con tipo OTRA / OTRO.
     */
    private void sumarAlInventario(DetalleCompraEntity detalle) {
        String nombre = detalle.getNombreArticulo();
        int cantidad = detalle.getCantidad().intValue();

        if (detalle.getTipo() == TipoArticulo.HERRAMIENTA) {
            HerramientaEntity herramienta = herramientaRepository.findFirstByNombreIgnoreCase(nombre);
            if (herramienta == null) {
                herramienta = new HerramientaEntity();
                herramienta.setNombre(nombre);
                herramienta.setTipo(TipoHerramienta.OTRA);
                herramienta.setCantidad(0);
                log.info("Herramienta '{}' no existe, se registra como nueva", nombre);
            }
            int actual = herramienta.getCantidad() == null ? 0 : herramienta.getCantidad();
            herramienta.setCantidad(actual + cantidad);
            herramientaRepository.save(herramienta);
        } else {
            MaterialEntity material = materialRepository.findFirstByNombreIgnoreCase(nombre);
            if (material == null) {
                material = new MaterialEntity();
                material.setNombre(nombre);
                material.setTipo(TipoMaterial.OTRO);
                material.setCantidad(0);
                log.info("Material '{}' no existe, se registra como nuevo", nombre);
            }
            int actual = material.getCantidad() == null ? 0 : material.getCantidad();
            material.setCantidad(actual + cantidad);
            materialRepository.save(material);
        }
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
