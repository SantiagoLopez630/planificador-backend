package com.example.planificador.security;

import com.example.planificador.config.AppProperties;
import com.example.planificador.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

@Service
@Slf4j
public class JwtService {

    private static final String EMISOR = "planificador";
    private static final String SECRETO_POR_DEFECTO = "cambia-esta-clave-de-desarrollo";

    private final SecretKey clave;
    private final Duration duracion;

    public JwtService(AppProperties props) {
        String secreto = props.getJwt().getSecret();
        if (secreto == null || secreto.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "app.jwt.secret debe tener al menos 32 caracteres (define la variable JWT_SECRET).");
        }
        if (secreto.startsWith(SECRETO_POR_DEFECTO)) {
            log.warn("⚠ Usando la clave JWT de desarrollo. Define JWT_SECRET antes de publicar la app.");
        }
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.duracion = Duration.ofMinutes(Math.max(1, props.getJwt().getExpiracionMinutos()));
    }

    public long getExpiracionSegundos() {
        return duracion.toSeconds();
    }

    public String generarToken(Usuario usuario) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .issuer(EMISOR)
                .subject(String.valueOf(usuario.getId()))
                .claim("email", usuario.getEmail())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(duracion)))
                .signWith(clave)
                .compact();
    }

    public Optional<UsuarioAutenticado> leer(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(clave)
                    .requireIssuer(EMISOR)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            Long id = Long.valueOf(claims.getSubject());
            String email = claims.get("email", String.class);
            return Optional.of(new UsuarioAutenticado(id, email));
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("JWT rechazado: {}", e.getMessage());
            return Optional.empty();
        }
    }
}
