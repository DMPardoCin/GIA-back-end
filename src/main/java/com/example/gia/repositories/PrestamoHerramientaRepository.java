package com.example.gia.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.PrestamoHerramientaEntity;

@Repository
public interface PrestamoHerramientaRepository extends JpaRepository<PrestamoHerramientaEntity, Long> {
    List<PrestamoHerramientaEntity> findByFechaPrestamo(LocalDate fecha);

    List<PrestamoHerramientaEntity> findByEmpleadoId(Long id);

    List<PrestamoHerramientaEntity> findByHerramientaId(Long id);

    // Prestamos abiertos (sin devolver) de una herramienta
    long countByHerramientaIdAndFechaDevolucionIsNull(Long herramientaId);

    @Query("""
            SELECT p FROM PrestamoHerramientaEntity p
            LEFT JOIN p.herramienta h
            LEFT JOIN p.empleado e
            WHERE (:herramienta IS NULL OR LOWER(h.nombre) LIKE LOWER(CONCAT('%', :herramienta, '%')))
              AND (:empleado IS NULL OR LOWER(e.nombre) LIKE LOWER(CONCAT('%', :empleado, '%')))
            ORDER BY p.fechaPrestamo DESC
            """)
    List<PrestamoHerramientaEntity> buscar(@Param("herramienta") String herramienta,
            @Param("empleado") String empleado);

}
