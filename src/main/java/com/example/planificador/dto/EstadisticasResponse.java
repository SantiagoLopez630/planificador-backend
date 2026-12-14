package com.example.planificador.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EstadisticasResponse {
    private long segundosEnfoqueTotal;
    private long segundosEnfoqueHoy;
    private long segundosEnfoqueSemana;
    private int diasAccedidos;
    private int rachaDias;
    private int rachaMaxima;
    private int tareasCompletadas;
    private long tareasPendientes;
    private int tareasEliminadas;
}
