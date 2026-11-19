package com.example.gia.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.DetalleCompraEntity;

@Repository 
public interface DetalleCompraRepository extends JpaRepository<DetalleCompraEntity,Long>{
    public Optional<DetalleCompraEntity> findByProveedorId(Long id);
    public Optional<DetalleCompraEntity> findByNombreArticulo(String nombreArticulo);
}
