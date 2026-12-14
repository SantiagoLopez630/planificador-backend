package com.example.planificador.service;

import com.example.planificador.dto.AuthResponse;
import com.example.planificador.dto.LoginRequest;
import com.example.planificador.dto.RegistroRequest;
import com.example.planificador.dto.UsuarioDto;
import com.example.planificador.exception.ConflictoException;
import com.example.planificador.exception.CredencialesInvalidasException;
import com.example.planificador.model.Usuario;
import com.example.planificador.repository.UsuarioRepository;
import com.example.planificador.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse registrar(RegistroRequest req) {
        String email = normalizarEmail(req.getEmail());
        if (usuarios.existsByEmail(email)) {
            throw new ConflictoException(
                    "Ya existe una cuenta con ese correo. Inicia sesión.");
        }
        Usuario usuario = Usuario.builder()
                .nombre(req.getNombre().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .zonaHoraria(UsuarioService.zonaOPorDefecto(req.getZonaHoraria()))
                .ultimoLoginEn(Instant.now())
                .build();
        return respuesta(usuarios.save(usuario));
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        final String mensaje = "Correo o contraseña incorrectos.";
        Usuario usuario = usuarios.findByEmail(normalizarEmail(req.getEmail()))
                .orElseThrow(() -> new CredencialesInvalidasException(mensaje));

        if (!passwordEncoder.matches(req.getPassword(), usuario.getPasswordHash())) {
            throw new CredencialesInvalidasException(mensaje);
        }
        usuario.setUltimoLoginEn(Instant.now());
        return respuesta(usuario);
    }

    private AuthResponse respuesta(Usuario usuario) {
        return AuthResponse.builder()
                .token(jwtService.generarToken(usuario))
                .expiraEnSegundos(jwtService.getExpiracionSegundos())
                .usuario(UsuarioDto.desde(usuario))
                .build();
    }

    private static String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
