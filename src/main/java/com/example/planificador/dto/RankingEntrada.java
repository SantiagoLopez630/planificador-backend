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
public class RankingEntrada {
    private int posicion;
    private Long usuarioId;
    private String nombre;
    private String avatarUrl;
    private long segundos;
    private String tiempo;
    private boolean esUsuarioActual;
}
