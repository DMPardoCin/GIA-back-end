package com.example.gia.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.HerramientaEntity;
import com.example.gia.entities.MaterialEntity;
import com.example.gia.entities.TipoHerramienta;

@Repository
public interface HerramientaRepository extends JpaRepository<HerramientaEntity, Long> {
    List<HerramientaEntity> findByTipo(TipoHerramienta tipo);

    HerramientaEntity findByNombre(String nombre);

    HerramientaEntity findFirstByNombreIgnoreCase(String nombre);

    @Query("""
            SELECT h FROM HerramientaEntity h
            WHERE (:tipo IS NULL OR h.tipo = :tipo)
              AND (:nombre IS NULL
                   OR LOWER(h.nombre) LIKE LOWER(CONCAT('%', CAST(:nombre AS string), '%')))
            """)
    List<HerramientaEntity> buscar(@Param("tipo") TipoHerramienta tipo,
            @Param("nombre") String nombre);
}
