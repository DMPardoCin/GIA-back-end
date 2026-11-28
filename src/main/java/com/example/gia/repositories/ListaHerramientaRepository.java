package com.example.gia.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.ListaHerramientaEntity;

@Repository 
public interface ListaHerramientaRepository extends JpaRepository<ListaHerramientaEntity,Long>{
    List<ListaHerramientaEntity> findByModeloReferencia(String referencia);
    List<ListaHerramientaEntity> findByHerramientaId(Long id);
}
