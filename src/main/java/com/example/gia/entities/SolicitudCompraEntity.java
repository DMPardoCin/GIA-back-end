package com.example.gia.entities;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Entity 
@Data 
@Table(name="Solicitud_compra")
public class SolicitudCompraEntity extends BaseEntity{

    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    private EstadoSolicitudCompra estado;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany (mappedBy = "solicitudCompra")
    private List<DetalleSolicitudCompraEntity>detalles=new ArrayList<>();

    
}
