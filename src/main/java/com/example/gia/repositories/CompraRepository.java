package com.example.gia.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.CompraEntity;

@Repository 
public interface CompraRepository extends JpaRepository<CompraEntity,Long>{
    List<CompraEntity> findByFecha(LocalDate fecha);
}
