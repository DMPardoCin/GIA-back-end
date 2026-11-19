package com.example.gia.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.PrestamoHerramientaEntity;

@Repository 
public interface PrestamoHerramientaRepository extends JpaRepository<PrestamoHerramientaEntity,Long>{
    public List<PrestamoHerramientaEntity> findByFechaPrestamo(LocalDate fecha);
    public List<PrestamoHerramientaEntity> findByEmpleadoId(Long id);
    public List<PrestamoHerramientaEntity> findByHerramientaId(Long id);
}
