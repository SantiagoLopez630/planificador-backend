package com.example.planificador.service;

import com.example.planificador.dto.RankingEntrada;
import com.example.planificador.dto.RankingResponse;
import com.example.planificador.model.Usuario;
import com.example.planificador.repository.EnfoqueDiarioRepository;
import com.example.planificador.repository.RankingFila;
import com.example.planificador.util.SemanaUtil;
import com.example.planificador.util.TiempoUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RankingService {

    private final UsuarioService usuarioService;
    private final EnfoqueDiarioRepository enfoque;

    @Transactional(readOnly = true)
    public RankingResponse semanal(Long usuarioId, String inicioSemana, int limite) {
        Usuario yo = usuarioService.requerir(usuarioId);
        LocalDate hoy = LocalDate.now(UsuarioService.zonaDe(yo));
        LocalDate inicio = SemanaUtil.inicioSemana(hoy, SemanaUtil.primerDia(inicioSemana));
        LocalDate fin = SemanaUtil.finSemana(inicio);

        List<RankingFila> filas = enfoque.ranking(inicio, fin);

        List<RankingEntrada> entradas = new ArrayList<>();
        Integer miPosicion = null;
        long misSegundos = 0;

        for (int i = 0; i < filas.size(); i++) {
            RankingFila f = filas.get(i);
            int posicion = i + 1;
            boolean soyYo = f.getUsuarioId().equals(usuarioId);
            long segundos = f.getSegundos() == null ? 0 : f.getSegundos();

            if (soyYo) {
                miPosicion = posicion;
                misSegundos = segundos;
            }
            if (posicion <= limite) {
                entradas.add(RankingEntrada.builder()
                        .posicion(posicion)
                        .usuarioId(f.getUsuarioId())
                        .nombre(f.getNombre())
                        .avatarUrl(f.getAvatarUrl())
                        .segundos(segundos)
                        .tiempo(TiempoUtil.formatearHHMM(segundos))
                        .esUsuarioActual(soyYo)
                        .build());
            }
        }

        return RankingResponse.builder()
                .inicioSemana(inicio)
                .finSemana(fin)
                .totalParticipantes(filas.size())
                .entradas(entradas)
                .miPosicion(miPosicion)
                .misSegundos(misSegundos)
                .miTiempo(TiempoUtil.formatearHHMM(misSegundos))
                .build();
    }
}
