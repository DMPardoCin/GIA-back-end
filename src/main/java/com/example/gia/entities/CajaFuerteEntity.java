package com.example.gia.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;
import lombok.Data;

@Data 
@Entity 
@Table(name="Caja_fuerte")
public class CajaFuerteEntity {
    
    @Id 
    @Column(name = "serial", insertable = false, updatable = false)
    @Generated(event = EventType.INSERT)
    private String serial;
    private Double precio;

    @Enumerated(EnumType.STRING)
    private EstadoCajaFuerte estado;
    private String observaciones;

    @ManyToOne 
    @JoinColumn (name="referencia") 
    private ModeloCajaFuerteEntity modelo;

    @ManyToMany 
    private List<EmpleadoEntity> empleados=new ArrayList<>();

}
