package com.example.gia.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Entity 
@Data
@Table(name="Empleado")
public class EmpleadoEntity extends PersonaEntity{

    @Column(unique = true)
    private String cedula;
    
    @Enumerated(EnumType.STRING)
    private CargoEmpleado cargo;

    // RN01: rol de acceso al sistema; obligatorio, se valida en EmpleadoService.
    // La columna admite null solo para no romper filas existentes al agregarla.
    @Enumerated(EnumType.STRING)
    private RolUsuario rol;

    @OneToMany (mappedBy = "empleado")
    private List<PrestamoHerramientaEntity>prestamos=new ArrayList<>();

    @ManyToMany(mappedBy = "empleados")
    private List<CajaFuerteEntity>cajasFuertes=new ArrayList<>();
}
