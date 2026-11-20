package com.example.gia.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.ListaMaterialEntity;

@Repository 
public interface ListaMaterialRepository extends JpaRepository<ListaMaterialEntity,Long>{
    List<ListaMaterialEntity> findByModeloReferencia(String referencia);
    List<ListaMaterialEntity> findByMaterialId(Long id);
}
