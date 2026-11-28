package com.example.gia.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;

@Data 
@Entity 
@Table(name="Cliente")
public class ClienteEntity extends PersonaEntity{
    @Column(unique = true)
    private String identificacion; //identificacion es mas general por si es persona natural o juridica
}
