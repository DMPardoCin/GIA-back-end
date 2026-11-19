package com.example.gia.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.CargoEmpleado;
import com.example.gia.entities.EmpleadoEntity;

@Repository 
public interface EmpleadoRepository extends JpaRepository<EmpleadoEntity,Long>{
    public Optional<EmpleadoEntity> findByCedula(String cedula);
    public Optional<EmpleadoEntity> findByTelefono(String telefono0);
    public Optional<EmpleadoEntity> findByEmail(String email);
    public Optional<EmpleadoEntity> findByCargo(CargoEmpleado cargo);

}
