package com.example.gia.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.DetalleSolicitudCompraEntity;

@Repository 
public interface DetalleSolicitudCompraRepository extends JpaRepository<DetalleSolicitudCompraEntity,Long>{

}
