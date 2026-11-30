package com.example.gia.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Entity
@Data
@EqualsAndHashCode(callSuper = true)
@Table(name = "Usuario")
public class UsuarioEntity extends BaseEntity {

    @Column(unique = true, nullable = false)
    private String username;

    // Hash BCrypt, nunca la contraseña en texto plano
    @ToString.Exclude
    @Column(nullable = false)
    private String password;

    // El rol no se guarda aqui: es el del empleado (RN01)
    @OneToOne // relacion unidireccional: un empleado tiene a lo sumo un usuario
    @JoinColumn(name = "id_empleado", unique = true, nullable = false)
    private EmpleadoEntity empleado;
}
