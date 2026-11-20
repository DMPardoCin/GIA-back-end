package com.example.gia.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.ProveedorEntity;

@Repository 
public interface ProveedorRepository extends JpaRepository<ProveedorEntity,Long>{
    ProveedorEntity findByNIT(String NIT);
    ProveedorEntity findByNombre(String nombre); //hay que asegurarse de que sea atributo único
    ProveedorEntity findByEmail(String email);
    ProveedorEntity findByTelefono(String telefono);

}
