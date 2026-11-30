package com.example.gia.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.CajaFuerteEntity;
import com.example.gia.entities.EstadoCajaFuerte;

@Repository
public interface CajaFuerteRepository extends JpaRepository<CajaFuerteEntity, String> {
  public Optional<CajaFuerteEntity> findBySerial(String serial);

  public CajaFuerteEntity findByModelo(String referencia);

  public CajaFuerteEntity findByEstado(EstadoCajaFuerte estado);

  @Query("""
      SELECT DISTINCT c FROM CajaFuerteEntity c
      LEFT JOIN c.empleados e
      WHERE (:estado IS NULL OR c.estado = :estado)
        AND LOWER(c.serial) LIKE :serial
        AND LOWER(c.modelo.referencia) LIKE :referencia
        AND (:encargado = '' OR LOWER(e.nombre) LIKE CONCAT('%', :encargado, '%'))
      """)
  List<CajaFuerteEntity> buscar(@Param("estado") EstadoCajaFuerte estado,
      @Param("serial") String serial,
      @Param("referencia") String referencia,
      @Param("encargado") String encargado);
}
