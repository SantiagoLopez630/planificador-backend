package com.example.planificador.service;

import com.example.planificador.dto.EstadisticasResponse;
import com.example.planificador.model.EstadisticaUsuario;
import com.example.planificador.model.Tarea;
import com.example.planificador.model.Usuario;
import com.example.planificador.repository.EnfoqueDiarioRepository;
import com.example.planificador.repository.EstadisticaUsuarioRepository;
import com.example.planificador.repository.TareaRepository;
import com.example.planificador.util.RachaCalculator;
import com.example.planificador.util.SemanaUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class EstadisticaService {

    private static final int SEGUNDOS_POR_DIA = 86_400;

    private final UsuarioService usuarioService;
    private final EstadisticaUsuarioRepository estadisticas;
    private final EnfoqueDiarioRepository enfoque;
    private final TareaRepository tareas;

    @Transactional
    public EstadisticasResponse obtener(Long usuarioId, String inicioSemana) {
        Usuario u = usuarioService.requerir(usuarioId);
        return construir(u, obtenerOCrear(usuarioId), inicioSemana);
    }

    @Transactional
    public EstadisticasResponse registrarAcceso(Long usuarioId, String inicioSemana) {
        Usuario u = usuarioService.requerir(usuarioId);
        EstadisticaUsuario e = obtenerOCrear(usuarioId);

        LocalDate hoy = LocalDate.now(UsuarioService.zonaDe(u));
        RachaCalculator.Resultado r = RachaCalculator.registrarAcceso(e.getUltimoDiaAcceso(), hoy, e.getRachaDias());

        if (r.esDiaNuevo()) {
            e.setDiasAccedidos(e.getDiasAccedidos() + 1);
            e.setUltimoDiaAcceso(hoy);
        }
        e.setRachaDias(r.rachaDias());
        e.setRachaMaxima(Math.max(e.getRachaMaxima(), r.rachaDias()));
        return construir(u, e, inicioSemana);
    }

    @Transactional
    public EstadisticasResponse sumarEnfoque(Long usuarioId, int segundos, String inicioSemana) {
        Usuario u = usuarioService.requerir(usuarioId);
        EstadisticaUsuario e = obtenerOCrear(usuarioId);
        LocalDate hoy = LocalDate.now(UsuarioService.zonaDe(u));

        int previo = enfoque.segundosDelDia(usuarioId, hoy).orElse(0);
        int aplicar = Math.min(segundos, SEGUNDOS_POR_DIA - previo);
        if (aplicar > 0) {
            enfoque.sumarSegundos(usuarioId, hoy, aplicar);
            e.setSegundosEnfoqueTotal(e.getSegundosEnfoqueTotal() + aplicar);
        }
        return construir(u, e, inicioSemana);
    }

    @Transactional
    public void registrarTareaCompletada(Long usuarioId, int delta) {
        EstadisticaUsuario e = obtenerOCrear(usuarioId);
        e.setTareasCompletadas(Math.max(0, e.getTareasCompletadas() + delta));
    }

    @Transactional
    public void registrarTareaEliminada(Long usuarioId) {
        EstadisticaUsuario e = obtenerOCrear(usuarioId);
        e.setTareasEliminadas(e.getTareasEliminadas() + 1);
    }

    private EstadisticaUsuario obtenerOCrear(Long usuarioId) {
        estadisticas.crearSiNoExiste(usuarioId);
        return estadisticas.findById(usuarioId).orElseThrow();
    }

    private EstadisticasResponse construir(Usuario u, EstadisticaUsuario e, String inicioSemana) {
        ZoneId zona = UsuarioService.zonaDe(u);
        LocalDate hoy = LocalDate.now(zona);
        DayOfWeek primerDia = SemanaUtil.primerDia(inicioSemana);
        LocalDate inicio = SemanaUtil.inicioSemana(hoy, primerDia);

        return EstadisticasResponse.builder()
                .segundosEnfoqueTotal(e.getSegundosEnfoqueTotal())
                .segundosEnfoqueHoy(enfoque.segundosDelDia(u.getId(), hoy).orElse(0))
                .segundosEnfoqueSemana(enfoque.sumaEntre(u.getId(), inicio, SemanaUtil.finSemana(inicio)))
                .diasAccedidos(e.getDiasAccedidos())
                .rachaDias(e.getRachaDias())
                .rachaMaxima(e.getRachaMaxima())
                .tareasCompletadas(e.getTareasCompletadas())
                .tareasPendientes(tareas.countByUsuarioIdAndEstado(u.getId(), Tarea.PENDIENTE))
                .tareasEliminadas(e.getTareasEliminadas())
                .build();
    }
}
