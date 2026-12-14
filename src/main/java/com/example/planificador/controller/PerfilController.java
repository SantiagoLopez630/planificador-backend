package com.example.planificador.controller;

import com.example.planificador.dto.PerfilRequest;
import com.example.planificador.dto.UsuarioDto;
import com.example.planificador.security.UsuarioAutenticado;
import com.example.planificador.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/perfil")
@RequiredArgsConstructor
@Tag(name = "Perfil", description = "Preferencias del usuario: alertas por correo, ranking y zona horaria.")
public class PerfilController {

    private final UsuarioService usuarioService;

    @GetMapping
    @Operation(summary = "Ver mi perfil")
    public UsuarioDto ver(@AuthenticationPrincipal UsuarioAutenticado actual) {
        return usuarioService.perfil(actual.id());
    }

    @PutMapping
    @Operation(summary = "Actualizar mi perfil", description = "Solo se modifican los campos enviados.")
    public UsuarioDto actualizar(@AuthenticationPrincipal UsuarioAutenticado actual,
                                 @Valid @RequestBody PerfilRequest req) {
        return usuarioService.actualizarPerfil(actual.id(), req);
    }
}
