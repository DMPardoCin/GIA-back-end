package com.example.gia.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.gia.entities.ClienteEntity;

@Repository
public interface ClienteRepository extends JpaRepository<ClienteEntity, Long> {
  public ClienteEntity findByIdentificacion(String identificacion);

  public ClienteEntity findByEmail(String email);

  public ClienteEntity findByTelefono(String telefono);

  @Query("""
      SELECT c FROM ClienteEntity c
      WHERE (:identificacion IS NULL OR LOWER(c.identificacion) LIKE LOWER(CONCAT('%', :identificacion, '%')))
      AND (:nombre IS NULL OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))
        AND (:email IS NULL OR LOWER(c.email) LIKE LOWER(CONCAT('%', :email, '%')))
        AND (:telefono IS NULL OR LOWER(c.telefono) LIKE LOWER(CONCAT('%', :telefono, '%')))

      """)
  List<ClienteEntity> buscar(@Param("nombre") String nombre,@Param("identificacion") String identificacion, @Param("email") String email,
      @Param("telefono") String telefono);
}
