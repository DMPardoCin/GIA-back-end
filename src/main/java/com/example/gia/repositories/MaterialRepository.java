package com.example.gia.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.MaterialEntity;
import com.example.gia.entities.TipoMaterial;

@Repository 
public interface MaterialRepository extends JpaRepository<MaterialEntity,Long>{
    public MaterialEntity findByNombre(String nombre);
    public MaterialEntity findFirstByNombreIgnoreCase(String nombre);
    public List<MaterialEntity> findByTipo(TipoMaterial tipo);

    @Query("""
      SELECT m FROM MaterialEntity m
      WHERE (:tipo IS NULL OR m.tipo = :tipo)
        AND (:nombre IS NULL
             OR LOWER(m.nombre) LIKE LOWER(CONCAT('%', CAST(:nombre AS string), '%')))
      """)
  List<MaterialEntity> buscar(@Param("tipo") TipoMaterial tipo,
      @Param("nombre") String nombre);
}
