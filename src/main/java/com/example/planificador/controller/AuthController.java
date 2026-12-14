package com.example.planificador.controller;

import com.example.planificador.dto.AuthResponse;
import com.example.planificador.dto.LoginRequest;
import com.example.planificador.dto.RegistroRequest;
import com.example.planificador.dto.UsuarioDto;
import com.example.planificador.security.UsuarioAutenticado;
import com.example.planificador.service.AuthService;
import com.example.planificador.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Registro y login con correo y contraseña. Devuelven un JWT.")
public class AuthController {

    private final AuthService authService;
    private final UsuarioService usuarioService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirements
    @Operation(summary = "Registrar una cuenta nueva", description = "Crea el usuario y devuelve su JWT.")
    public AuthResponse registrar(@Valid @RequestBody RegistroRequest req) {
        return authService.registrar(req);
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Iniciar sesión con correo y contraseña")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @GetMapping("/me")
    @Operation(summary = "Usuario autenticado", description = "Sirve para comprobar que el token guardado sigue vigente.")
    public UsuarioDto me(@AuthenticationPrincipal UsuarioAutenticado actual) {
        return usuarioService.perfil(actual.id());
    }
}
