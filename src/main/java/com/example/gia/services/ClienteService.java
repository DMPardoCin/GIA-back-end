package com.example.gia.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gia.entities.CajaFuerteEntity;
import com.example.gia.entities.ClienteEntity;
import com.example.gia.entities.EstadoCajaFuerte;
import com.example.gia.exceptions.EntityNotFoundException;
import com.example.gia.exceptions.IllegalOperationException;
import com.example.gia.repositories.ClienteRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ClienteService {
    @Autowired
    private ClienteRepository clienteRepository;

    private TextoUtils textoUtils = new TextoUtils();

    @Transactional
    public ClienteEntity createCliente(ClienteEntity cliente) throws IllegalOperationException {
        log.info("Iniciando creacion de cliente");
        if (cliente != null && cliente.getNombre() != null && !cliente.getNombre().isBlank()
                && cliente.getEmail() != null && !cliente.getEmail().isBlank()
                && cliente.getTelefono() != null && !cliente.getTelefono().isBlank()
                && cliente.getIdentificacion() != null && !cliente.getIdentificacion().isBlank()) {
            return clienteRepository.save(cliente);
        } else {
            throw new IllegalOperationException("Todos los campos deben estar llenos");
        }

    }

    @Transactional
    public ClienteEntity updateCliente(Long id, ClienteEntity cliente) throws EntityNotFoundException {
        log.info("Iniciando proceso de actuaclizacion de cliente");

        Optional<ClienteEntity> clienteOptional = clienteRepository.findById(id);
        if (clienteOptional.isEmpty()) {
            throw new EntityNotFoundException("cliente no encontrado");
        }

        ClienteEntity existingCliente = clienteOptional.get();
        if (cliente.getNombre() != null) {
            existingCliente.setNombre(cliente.getNombre());
        }
        if (cliente.getEmail() != null) {
            existingCliente.setEmail(cliente.getEmail());
        }
        if (cliente.getTelefono() != null) {
            existingCliente.setTelefono(cliente.getTelefono());
        }
        if (cliente.getIdentificacion() != null) {
            existingCliente.setIdentificacion(cliente.getIdentificacion());
        }

        log.info("termina proceso de actualizacion de cliente");
        return clienteRepository.save(existingCliente);
    }

    @Transactional
    public void deleteCliente(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de eliminacion de cliente");
        Optional<ClienteEntity> clieOptional = clienteRepository.findById(id);
        if (clieOptional.isEmpty()) {
            throw new EntityNotFoundException("cliente no encontrada");
        }

        clienteRepository.deleteById(id);
        log.info("Proceso de borrado terminado");
    }

    @Transactional(readOnly = true)
    public List<ClienteEntity> buscar(String nombre,String cedula, String email, String telefono) {
        String normalizada = textoUtils.normalizar(nombre);
        String patron = "%" + (normalizada == null ? "" : normalizada.toLowerCase()) + "%";

        String normalizadaC = textoUtils.normalizar(cedula);
        String patronC = "%" + (normalizadaC == null ? "" : normalizadaC.toLowerCase()) + "%";

        String normalizadaE = textoUtils.normalizar(email);
        String patronE = "%" + (normalizadaE == null ? "" : normalizadaE.toLowerCase()) + "%";

        String normalizadaT = textoUtils.normalizar(telefono);
        String patronT = "%" + (normalizadaT == null ? "" : normalizadaT.toLowerCase()) + "%";
        return clienteRepository.buscar(patron,patronC,patronE, patronT);
    }

}
