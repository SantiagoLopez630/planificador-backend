package com.example.planificador.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TareaEstadoRequest {

    @NotBlank(message = "El estado es obligatorio.")
    @Pattern(regexp = "Pendiente|Completada", message = "Estado inválido (Pendiente o Completada).")
    private String estado;
}
