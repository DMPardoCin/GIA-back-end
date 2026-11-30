package com.example.gia.dtos;

import java.util.ArrayList;
import java.util.List;

import com.example.gia.entities.RolUsuario;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class UsuarioDTO {
    private Long id;
    private String username;

    // Solo se recibe (crear / cambiar contraseña); nunca se devuelve en las respuestas
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    // Solo lectura: es el rol del empleado (RN01). Se cambia editando el empleado
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private RolUsuario rol;

    private EmpleadoDTO empleado;

    // Modulos que el rol puede usar; los calcula el back, el front los usa para mostrar pantallas
    private List<String> modulos = new ArrayList<>();
}
