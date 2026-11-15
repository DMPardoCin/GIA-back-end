package com.example.gia.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.ClienteEntity;

@Repository 
public interface ClienteRepository extends JpaRepository<ClienteEntity,Long>{
    ClienteEntity findByCedula(String cedula);
    ClienteEntity findByEmail(String email);
    ClienteEntity findByTelefono(String telefono);
}
