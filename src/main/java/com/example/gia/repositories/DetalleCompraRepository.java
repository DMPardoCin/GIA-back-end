package com.example.gia.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.gia.entities.DetalleCompraEntity;

public interface DetalleCompraRepository extends JpaRepository<DetalleCompraEntity,Long>{
    List<DetalleCompraEntity> findByProveedorId(Long id);
    List<DetalleCompraEntity>findByNombreArticulo(String nombreArticulo);
}
