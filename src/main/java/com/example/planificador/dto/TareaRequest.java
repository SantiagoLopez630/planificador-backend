package com.example.planificador.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class TareaRequest {

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 150, message = "El nombre no puede superar 150 caracteres.")
    private String nombre;

    @NotBlank(message = "La descripción es obligatoria.")
    @Size(max = 1000, message = "La descripción no puede superar 1000 caracteres.")
    private String descripcion;

    @NotNull(message = "La fecha límite es obligatoria.")
    private LocalDate fecha;

    @NotBlank(message = "La categoría es obligatoria.")
    @Pattern(regexp = "Desarrollo|Estudio|Personal", message = "Categoría inválida (Desarrollo, Estudio o Personal).")
    private String categoria;

    @NotBlank(message = "La prioridad es obligatoria.")
    @Pattern(regexp = "Crítica|Alta|Media|Baja", message = "Prioridad inválida (Crítica, Alta, Media o Baja).")
    private String prioridad;
}
