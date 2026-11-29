package com.example.gia.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.CompraEntity;
import com.example.gia.entities.EstadoSolicitudCompra;
import com.example.gia.entities.SolicitudCompraEntity;

@Repository
public interface CompraRepository extends JpaRepository<CompraEntity, Long> {
    List<CompraEntity> findByFecha(LocalDate fecha);

    @Query("""
            SELECT DISTINCT c FROM CompraEntity c
            LEFT JOIN c.detalles d
            WHERE (:proveedor IS NULL OR LOWER(c.proveedor.nombre) LIKE LOWER(CONCAT('%', :proveedor, '%')))
              AND (:nombre IS NULL OR LOWER(d.nombreArticulo) LIKE LOWER(CONCAT('%', :nombre, '%')))
            """)
    List<CompraEntity> buscar(@Param("proveedor") String proveedor,
            @Param("nombre") String nombre);
}
