package com.example.gia.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.ProveedorEntity;

@Repository 
public interface ProveedorRepository extends JpaRepository<ProveedorEntity,Long>{
    public ProveedorEntity findByNIT(String NIT);
    public ProveedorEntity findByNombre(String nombre); //hay que asegurarse de que sea atributo único
    public ProveedorEntity findByEmail(String email);
    public ProveedorEntity findByTelefono(String telefono);

}
