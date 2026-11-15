package com.example.gia.entities;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Data;

@Data 
@MappedSuperclass 
public class PersonaEntity extends BaseEntity{
    private String nombre;
    @Column(unique = true)
    private String email;
    @Column(unique = true)
    private String telefono;
    @Column(unique = true)
    private String cedula;
    
}
