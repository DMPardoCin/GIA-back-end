package com.example.gia.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.RolUsuario;
import com.example.gia.entities.UsuarioEntity;

@Repository
public interface UsuarioRepository extends JpaRepository<UsuarioEntity, Long> {
    UsuarioEntity findByUsernameIgnoreCase(String username);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmpleadoId(Long empleadoId);

    // El rol pertenece al empleado (RN01)
    List<UsuarioEntity> findByEmpleadoRol(RolUsuario rol);

    void deleteByEmpleadoId(Long empleadoId);
}
