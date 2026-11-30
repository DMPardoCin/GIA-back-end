package com.example.gia.dtos;

import com.example.gia.entities.CargoEmpleado;

import lombok.Data;

@Data 
public class EmpleadoDTO {
    private Long id;
    private String nombre;
    private String email;
    private String telefono;
    private String cedula;
    private CargoEmpleado cargo;
    


}
