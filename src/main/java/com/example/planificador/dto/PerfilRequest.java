package com.example.planificador.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PerfilRequest {

    @Size(min = 2, max = 120, message = "El nombre debe tener entre 2 y 120 caracteres.")
    private String nombre;

    private Boolean alertasCorreo;

    private Boolean mostrarEnRanking;

    @Size(max = 60)
    private String zonaHoraria;
}
