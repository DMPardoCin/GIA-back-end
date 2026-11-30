package com.example.gia.repositories;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.CargoEmpleado;
import com.example.gia.entities.EmpleadoEntity;
import com.example.gia.entities.RolUsuario;

@Repository 
public interface EmpleadoRepository extends JpaRepository<EmpleadoEntity,Long>{
    EmpleadoEntity findByCedula(String cedula);
    EmpleadoEntity findByTelefono(String telefono0);
    EmpleadoEntity findByEmail(String email);
    List<EmpleadoEntity> findByCargo(CargoEmpleado cargo);
    long countByRol(RolUsuario rol);

    @Query("""
            SELECT e FROM EmpleadoEntity e
            WHERE (:nombre IS NULL OR LOWER(e.nombre) LIKE LOWER(:nombre))
              AND (:cargo IS NULL OR e.cargo = :cargo)
              AND (:correo IS NULL OR LOWER(e.email) LIKE LOWER(:correo))
            """)
    List<EmpleadoEntity> buscar(@Param("nombre") String nombre,
            @Param("cargo") CargoEmpleado cargo,
            @Param("correo") String correo);
}
