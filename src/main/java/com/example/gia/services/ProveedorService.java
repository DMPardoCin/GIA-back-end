package com.example.gia.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import com.example.gia.entities.HerramientaEntity;
import com.example.gia.entities.ProveedorEntity;
import com.example.gia.entities.TipoHerramienta;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.ProveedorRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ProveedorService {
    @Autowired
    private ProveedorRepository proveedorRepository;
    
    private TextoUtils textoUtils = new TextoUtils();

    @Transactional
    public ProveedorEntity createProveedor(ProveedorEntity proveedor) throws IllegalOperationException {
        log.info("Iniciando creacion de proveedor");
        if (proveedor != null && proveedor.getNombre() != null && !proveedor.getNombre().isBlank()
                && proveedor.getEmail() != null && !proveedor.getEmail().isBlank()
                && proveedor.getTelefono() != null && !proveedor.getTelefono().isBlank()
                && proveedor.getNIT() != null && !proveedor.getNIT().isBlank()) {
            proveedor.setId(null); // un proveedor nuevo nunca debe sobrescribir uno existente
            return proveedorRepository.save(proveedor);
        }
        throw new IllegalOperationException("Todos los campos obligatorios del proveedor deben estar llenos");
    }

    @Transactional
    public ProveedorEntity updateProveedor(Long id, ProveedorEntity proveedor) throws EntityNotFoundException {
        Optional<ProveedorEntity> proveedorOptional = proveedorRepository.findById(id);
        if (proveedorOptional.isEmpty()) {
            throw new EntityNotFoundException("proveedor no encontrado");
        }
        ProveedorEntity existing = proveedorOptional.get();
        if (proveedor.getNombre() != null) {
            existing.setNombre(proveedor.getNombre());
        }
        if (proveedor.getEmail() != null) {
            existing.setEmail(proveedor.getEmail());
        }
        if (proveedor.getTelefono() != null) {
            existing.setTelefono(proveedor.getTelefono());
        }
        if (proveedor.getNIT() != null) {
            existing.setNIT(proveedor.getNIT());
        }
        return proveedorRepository.save(existing);
    }

    @Transactional
    public void deleteProveedor(Long id) throws EntityNotFoundException {
        if (proveedorRepository.findById(id).isEmpty()) {
            throw new EntityNotFoundException("proveedor no encontrado");
        }
        proveedorRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public ProveedorEntity buscarPorNIT(String nit) {
        return proveedorRepository.findByNIT(nit);
    }

    @Transactional(readOnly = true)
    public ProveedorEntity buscarPorNombre(String nombre) {
        return proveedorRepository.findByNombre(nombre);
    }

    @Transactional(readOnly = true)
    public ProveedorEntity buscarPorEmail(String email) {
        return proveedorRepository.findByEmail(email);
    }

    @Transactional(readOnly = true)
    public ProveedorEntity buscarPorTelefono(String telefono) {
        return proveedorRepository.findByTelefono(telefono);
    }

    @Transactional(readOnly = true)
    public List<ProveedorEntity> buscar(String nombre) {
        String normalizada = textoUtils.normalizar(nombre);
        String patron = "%" + (normalizada == null ? "" : normalizada.toLowerCase()) + "%";
        return proveedorRepository.buscar(nombre);
    }

    
}
