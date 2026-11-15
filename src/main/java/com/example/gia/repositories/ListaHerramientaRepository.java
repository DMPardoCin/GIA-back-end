package com.example.gia.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.ListaHerramientaEntity;

@Repository 
public interface ListaHerramientaRepository extends JpaRepository<ListaHerramientaEntity,Long>{
    public List<ListaHerramientaEntity> findByModeloReferencia(String referencia);
    public List<ListaHerramientaEntity> findByHerramientaId(Long id);
}
