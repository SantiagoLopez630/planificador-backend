package com.example.planificador.controller;

import com.example.planificador.exception.ServicioNoDisponibleException;
import com.example.planificador.model.Usuario;
import com.example.planificador.security.UsuarioAutenticado;
import com.example.planificador.service.UsuarioService;
import com.example.planificador.service.alertas.AlertaCorreoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/alertas")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Alertas", description = "Utilidades de las alertas por correo.")
public class AlertaController {

    private final UsuarioService usuarioService;
    private final AlertaCorreoService alertaService;

    @PostMapping("/probar")
    @Operation(summary = "Enviarme un correo de prueba", description = "Comprueba que el SMTP del servidor funciona.")
    public Map<String, Object> probar(@AuthenticationPrincipal UsuarioAutenticado actual) {
        Usuario u = usuarioService.requerir(actual.id());
        try {
            alertaService.enviarCorreoDePrueba(u);
        } catch (ServicioNoDisponibleException e) {
            throw e;
        } catch (Exception e) {
            log.error("Fallo al enviar el correo de prueba", e);
            throw new ServicioNoDisponibleException("No se pudo enviar el correo: " + e.getMessage());
        }
        return Map.of("enviado", true, "destino", u.getEmail());
    }
}
