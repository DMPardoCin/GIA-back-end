package com.example.gia.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.MaterialEntity;
import com.example.gia.entities.TipoMaterial;

@Repository 
public interface MaterialRepository extends JpaRepository<MaterialEntity,Long>{
    public MaterialEntity findByNombre(String nombre);
    public List<MaterialEntity> findByTipo(TipoMaterial tipo);
}
