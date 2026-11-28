package com.example.gia.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.HerramientaEntity;
import com.example.gia.entities.TipoHerramienta;


@Repository 
public interface HerramientaRepository extends JpaRepository<HerramientaEntity,Long>{
    List<HerramientaEntity> findByTipo(TipoHerramienta tipo);
    HerramientaEntity findByNombre(String nombre);
}
