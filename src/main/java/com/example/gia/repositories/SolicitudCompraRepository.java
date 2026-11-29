package com.example.gia.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.CajaFuerteEntity;
import com.example.gia.entities.EstadoCajaFuerte;
import com.example.gia.entities.EstadoSolicitudCompra;
import com.example.gia.entities.SolicitudCompraEntity;

@Repository
public interface SolicitudCompraRepository extends JpaRepository<SolicitudCompraEntity, Long> {
    List<SolicitudCompraEntity> findByFecha(LocalDate fecha);

    @Query("""
            SELECT DISTINCT s FROM SolicitudCompraEntity s
            LEFT JOIN s.detalles d
            WHERE (:estado IS NULL OR s.estado = :estado)
              AND (:nombre IS NULL OR LOWER(d.nombreArticulo) LIKE LOWER(CONCAT('%', :nombre, '%')))
            """)
    List<SolicitudCompraEntity> buscar(@Param("estado") EstadoSolicitudCompra estado,
            @Param("nombre") String nombre);
}
