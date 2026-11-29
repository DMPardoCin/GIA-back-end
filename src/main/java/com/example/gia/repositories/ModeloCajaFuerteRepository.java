package com.example.gia.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.ModeloCajaFuerteEntity;

@Repository
public interface ModeloCajaFuerteRepository extends JpaRepository<ModeloCajaFuerteEntity, String> {

    @Query("""
            SELECT m FROM ModeloCajaFuerteEntity m
            WHERE (:referencia IS NULL
                   OR LOWER(m.referencia) LIKE LOWER(CONCAT('%', CAST(:referencia AS string), '%')))
              AND (:descripcion IS NULL
                   OR LOWER(m.descripcion) LIKE LOWER(CONCAT('%', CAST(:descripcion AS string), '%')))
            """)
    List<ModeloCajaFuerteEntity> buscar(@Param("referencia") String referencia,
            @Param("descripcion") String descripcion);
}
