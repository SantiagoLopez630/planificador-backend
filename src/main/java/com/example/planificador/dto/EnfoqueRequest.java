package com.example.planificador.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EnfoqueRequest {

    @Min(value = 1, message = "Debe ser al menos 1 segundo.")
    @Max(value = 3600, message = "No se aceptan más de 3600 segundos por envío.")
    private int segundos;
}
