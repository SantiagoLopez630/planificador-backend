package com.example.planificador.controller;

import com.example.planificador.dto.RankingResponse;
import com.example.planificador.security.UsuarioAutenticado;
import com.example.planificador.service.RankingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ranking")
@RequiredArgsConstructor
@Tag(name = "Ranking", description = "Ranking semanal por tiempo de enfoque.")
public class RankingController {

    private final RankingService rankingService;

    @GetMapping
    @Operation(summary = "Ranking de la semana actual (Focus Time This Week)")
    public RankingResponse semanal(@AuthenticationPrincipal UsuarioAutenticado actual,
                                   @Parameter(description = "LUNES (por defecto) o DOMINGO")
                                   @RequestParam(defaultValue = "LUNES") String inicio,
                                   @Parameter(description = "Máximo de filas (1-100)")
                                   @RequestParam(defaultValue = "50") int limite) {
        int tope = Math.max(1, Math.min(100, limite));
        return rankingService.semanal(actual.id(), inicio, tope);
    }
}
