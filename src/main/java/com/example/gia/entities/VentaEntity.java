package com.example.gia.entities;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Entity 
@Data 
@Table (name="venta")
public class VentaEntity extends BaseEntity{
    private LocalDate fecha;
    private String observaciones;

    @ManyToOne 
    @JoinColumn(name = "id_cliente")
    private ClienteEntity cliente;

    @OneToMany
    @JoinColumn(name = "id_venta")
    private List<CajaFuerteEntity> cajasFuertes;
    

    
}
