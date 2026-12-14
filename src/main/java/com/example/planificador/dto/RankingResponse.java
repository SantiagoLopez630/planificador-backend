package com.example.planificador.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RankingResponse {
    private LocalDate inicioSemana;
    private LocalDate finSemana;
    private int totalParticipantes;
    private List<RankingEntrada> entradas;
    private Integer miPosicion;
    private long misSegundos;
    private String miTiempo;
}
