package com.example.gia.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.SolicitudCompraEntity;

@Repository 
public interface SolicitudCompraRepository extends JpaRepository<SolicitudCompraEntity,String>{
    List<SolicitudCompraEntity> findByFecha(LocalDate fecha);
}
