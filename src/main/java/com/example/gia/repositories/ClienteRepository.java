package com.example.gia.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.ClienteEntity;

@Repository 
public interface ClienteRepository extends JpaRepository<ClienteEntity,Long>{
    public ClienteEntity findByCedula(String cedula);
    public ClienteEntity findByEmail(String email);
    public ClienteEntity findByTelefono(String telefono);
}
