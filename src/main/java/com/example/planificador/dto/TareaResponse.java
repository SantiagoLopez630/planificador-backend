package com.example.planificador.dto;

import com.example.planificador.model.Tarea;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TareaResponse {
    private Long id;
    private String nombre;
    private String descripcion;
    private LocalDate fecha;
    private String estado;
    private String status;
    private String categoria;
    private String prioridad;
    private Instant completadaEn;

    public static TareaResponse desde(Tarea t) {
        return TareaResponse.builder()
                .id(t.getId())
                .nombre(t.getNombre())
                .descripcion(t.getDescripcion())
                .fecha(t.getFechaLimite())
                .estado(t.getEstado())
                .status(t.estaCompletada() ? "COMPLETADA" : "PORHACER")
                .categoria(t.getCategoria())
                .prioridad(t.getPrioridad())
                .completadaEn(t.getCompletadaEn())
                .build();
    }
}
