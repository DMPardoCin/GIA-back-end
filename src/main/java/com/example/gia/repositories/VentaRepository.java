package com.example.gia.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.VentaEntity;

@Repository
public interface VentaRepository extends JpaRepository<VentaEntity, Long> {
    List<VentaEntity> findByFecha(LocalDate fecha);

    @Query("""
            SELECT DISTINCT v FROM VentaEntity v
            LEFT JOIN v.cliente cliente
            LEFT JOIN v.cajasFuertes caja
            WHERE (:cliente IS NULL OR LOWER(cliente.nombre) LIKE LOWER(:cliente))
              AND (:serial IS NULL OR LOWER(caja.serial) LIKE LOWER(:serial))
            """)
    List<VentaEntity> buscar(@Param("cliente") String cliente,
            @Param("serial") String serial);
}
