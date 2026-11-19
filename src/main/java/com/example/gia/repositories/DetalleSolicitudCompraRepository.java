package com.example.gia.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.DetalleSolicitudCompraEntity;
import com.example.gia.entities.TipoArticulo;

@Repository 
public interface DetalleSolicitudCompraRepository extends JpaRepository<DetalleSolicitudCompraEntity,Long>{
    
    public Optional<DetalleSolicitudCompraEntity> findByTipo(TipoArticulo tipo);
    public Optional<DetalleSolicitudCompraEntity> findByNombreArticulo(String nombre);
}
