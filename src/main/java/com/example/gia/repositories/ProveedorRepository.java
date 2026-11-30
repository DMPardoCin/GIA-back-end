package com.example.gia.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.MaterialEntity;
import com.example.gia.entities.ProveedorEntity;
import com.example.gia.entities.TipoMaterial;

@Repository
public interface ProveedorRepository extends JpaRepository<ProveedorEntity, Long> {
    ProveedorEntity findByNIT(String NIT);

    ProveedorEntity findByNombre(String nombre); // hay que asegurarse de que sea atributo único

    ProveedorEntity findByEmail(String email);

    ProveedorEntity findByTelefono(String telefono);

    @Query("""
            SELECT p FROM ProveedorEntity p
            WHERE (:nombre IS NULL
                   OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', CAST(:nombre AS string), '%')))
            """)
    List<ProveedorEntity> buscar(@Param("nombre") String nombre);

}
