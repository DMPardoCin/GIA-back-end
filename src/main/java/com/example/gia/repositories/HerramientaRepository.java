package com.example.gia.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.HerramientaEntity;
import com.example.gia.entities.TipoHerramienta;


@Repository 
public interface HerramientaRepository extends JpaRepository<HerramientaEntity,Long>{
    public Optional<HerramientaEntity> findByTipo(TipoHerramienta tipo);
    public Optional<HerramientaEntity> findByNombre(String nombre);
}
