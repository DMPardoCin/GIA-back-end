package com.example.gia.repositories;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.gia.entities.CajaFuerteEntity;
import com.example.gia.entities.EstadoCajaFuerte;

@Repository
public interface CajaFuerteRepository extends JpaRepository<CajaFuerteEntity,String>{
    public CajaFuerteEntity findBySerial(String serial);
    public CajaFuerteEntity findByReferencia(String referencia);
    public CajaFuerteEntity findByEstado(EstadoCajaFuerte estado);
}
