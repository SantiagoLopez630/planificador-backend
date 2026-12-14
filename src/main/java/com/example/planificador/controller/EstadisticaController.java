package com.example.planificador.controller;

import com.example.planificador.dto.EnfoqueRequest;
import com.example.planificador.dto.EstadisticasResponse;
import com.example.planificador.security.UsuarioAutenticado;
import com.example.planificador.service.EstadisticaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/estadisticas")
@RequiredArgsConstructor
@Tag(name = "Estadísticas", description = "Tiempo de enfoque, días accedidos, racha y tareas del usuario autenticado.")
public class EstadisticaController {

    private static final String INICIO_SEMANA_DOC = "Primer día de la semana: LUNES (por defecto) o DOMINGO";

    private final EstadisticaService estadisticaService;

    @GetMapping
    @Operation(summary = "Mis estadísticas")
    public EstadisticasResponse obtener(@AuthenticationPrincipal UsuarioAutenticado actual,
                                        @Parameter(description = INICIO_SEMANA_DOC)
                                        @RequestParam(defaultValue = "LUNES") String inicio) {
        return estadisticaService.obtener(actual.id(), inicio);
    }

    @PostMapping("/acceso")
    @Operation(summary = "Registrar el acceso de hoy",
            description = "Cuenta el día accedido y actualiza la racha. Llamar una vez al abrir la app (es idempotente por día).")
    public EstadisticasResponse acceso(@AuthenticationPrincipal UsuarioAutenticado actual,
                                       @Parameter(description = INICIO_SEMANA_DOC)
                                       @RequestParam(defaultValue = "LUNES") String inicio) {
        return estadisticaService.registrarAcceso(actual.id(), inicio);
    }

    @PostMapping("/enfoque")
    @Operation(summary = "Sumar segundos de enfoque",
            description = "Suma los segundos nuevos al total y al día de hoy (alimenta el ranking semanal).")
    public EstadisticasResponse enfoque(@AuthenticationPrincipal UsuarioAutenticado actual,
                                        @Valid @RequestBody EnfoqueRequest req,
                                        @Parameter(description = INICIO_SEMANA_DOC)
                                        @RequestParam(defaultValue = "LUNES") String inicio) {
        return estadisticaService.sumarEnfoque(actual.id(), req.getSegundos(), inicio);
    }
}
