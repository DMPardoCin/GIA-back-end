package com.example.gia.entities;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Data 
@Entity 
@Table(name="Cliente")
public class ClienteEntity extends PersonaEntity{
    @Column(unique = true)
    private String identificacion; //identificacion es mas general por si es persona natural o juridica
    @OneToMany (mappedBy = "cliente")
    private List<VentaEntity> ventas;
}
