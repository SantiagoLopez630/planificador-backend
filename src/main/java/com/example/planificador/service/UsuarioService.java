package com.example.planificador.service;

import com.example.planificador.dto.PerfilRequest;
import com.example.planificador.dto.UsuarioDto;
import com.example.planificador.exception.CredencialesInvalidasException;
import com.example.planificador.exception.SolicitudInvalidaException;
import com.example.planificador.model.Usuario;
import com.example.planificador.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DateTimeException;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    public static final String ZONA_POR_DEFECTO = "America/Bogota";

    private final UsuarioRepository usuarios;

    @Transactional(readOnly = true)
    public Usuario requerir(Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new CredencialesInvalidasException("La sesión ya no es válida. Inicia sesión de nuevo."));
    }

    @Transactional(readOnly = true)
    public UsuarioDto perfil(Long id) {
        return UsuarioDto.desde(requerir(id));
    }

    @Transactional
    public UsuarioDto actualizarPerfil(Long id, PerfilRequest req) {
        Usuario u = requerir(id);
        if (req.getNombre() != null && !req.getNombre().isBlank()) {
            u.setNombre(req.getNombre().trim());
        }
        if (req.getAlertasCorreo() != null) {
            u.setAlertasCorreo(req.getAlertasCorreo());
        }
        if (req.getMostrarEnRanking() != null) {
            u.setMostrarEnRanking(req.getMostrarEnRanking());
        }
        if (req.getZonaHoraria() != null && !req.getZonaHoraria().isBlank()) {
            u.setZonaHoraria(validarZona(req.getZonaHoraria()));
        }
        return UsuarioDto.desde(usuarios.save(u));
    }

    public static String validarZona(String zona) {
        try {
            return ZoneId.of(zona.trim()).getId();
        } catch (DateTimeException e) {
            throw new SolicitudInvalidaException("Zona horaria inválida: " + zona);
        }
    }

    public static String zonaOPorDefecto(String zona) {
        if (zona == null || zona.isBlank()) {
            return ZONA_POR_DEFECTO;
        }
        try {
            return ZoneId.of(zona.trim()).getId();
        } catch (DateTimeException e) {
            return ZONA_POR_DEFECTO;
        }
    }

    public static ZoneId zonaDe(Usuario u) {
        try {
            return ZoneId.of(u.getZonaHoraria());
        } catch (DateTimeException | NullPointerException e) {
            return ZoneId.of(ZONA_POR_DEFECTO);
        }
    }
}
