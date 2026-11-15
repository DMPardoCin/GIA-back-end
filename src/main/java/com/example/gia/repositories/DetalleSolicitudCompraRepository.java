package com.example.gia.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.DetalleSolicitudCompraEntity;
import com.example.gia.entities.TipoArticulo;

@Repository 
public interface DetalleSolicitudCompraRepository extends JpaRepository<DetalleSolicitudCompraEntity,Long>{
    
    public List<DetalleSolicitudCompraEntity> findByTipo(TipoArticulo tipo);
    public List<DetalleSolicitudCompraEntity> findByNombre(String nombre);
}
