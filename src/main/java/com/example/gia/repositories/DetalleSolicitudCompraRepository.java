package com.example.gia.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.DetalleSolicitudCompraEntity;
import com.example.gia.entities.TipoArticulo;

@Repository 
public interface DetalleSolicitudCompraRepository extends JpaRepository<DetalleSolicitudCompraEntity,Long>{
    
    List<DetalleSolicitudCompraEntity> findByTipo(TipoArticulo tipo);
    List<DetalleSolicitudCompraEntity> findByNombreArticulo(String nombre);
}
