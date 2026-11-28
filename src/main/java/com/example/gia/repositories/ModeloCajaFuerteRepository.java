package com.example.gia.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.ModeloCajaFuerteEntity;

@Repository 
public interface ModeloCajaFuerteRepository extends JpaRepository<ModeloCajaFuerteEntity,String>{
    
}
