package com.example.gia.repositories;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.CargoEmpleado;
import com.example.gia.entities.EmpleadoEntity;

@Repository 
public interface EmpleadoRepository extends JpaRepository<EmpleadoEntity,Long>{
    EmpleadoEntity findByCedula(String cedula);
    EmpleadoEntity findByTelefono(String telefono0);
    EmpleadoEntity findByEmail(String email);
    List<EmpleadoEntity> findByCargo(CargoEmpleado cargo);

}
