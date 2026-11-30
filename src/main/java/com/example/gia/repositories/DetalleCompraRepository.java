package com.example.gia.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.DetalleCompraEntity;

@Repository 
public interface DetalleCompraRepository extends JpaRepository<DetalleCompraEntity,Long>{
    List<DetalleCompraEntity> findByNombreArticulo(String nombreArticulo);
    List<DetalleCompraEntity> findByCompraId(Long compraId);
}
