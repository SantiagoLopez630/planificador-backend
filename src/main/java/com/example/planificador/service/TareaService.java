package com.example.planificador.service;

import com.example.planificador.dto.TareaEstadoRequest;
import com.example.planificador.dto.TareaRequest;
import com.example.planificador.dto.TareaResponse;
import com.example.planificador.exception.RecursoNoEncontradoException;
import com.example.planificador.exception.SolicitudInvalidaException;
import com.example.planificador.model.Tarea;
import com.example.planificador.model.Usuario;
import com.example.planificador.repository.TareaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TareaService {

    private final TareaRepository tareas;
    private final UsuarioService usuarioService;
    private final EstadisticaService estadisticaService;

    @Transactional(readOnly = true)
    public List<TareaResponse> listar(Long usuarioId) {
        return tareas.findByUsuarioIdOrderByFechaLimiteAscIdAsc(usuarioId).stream()
                .map(TareaResponse::desde)
                .toList();
    }

    @Transactional
    public TareaResponse crear(Long usuarioId, TareaRequest req) {
        validarFecha(req.getFecha());
        Usuario dueno = usuarioService.requerir(usuarioId);
        Tarea tarea = Tarea.builder()
                .usuario(dueno)
                .nombre(req.getNombre().trim())
                .descripcion(req.getDescripcion().trim())
                .fechaLimite(req.getFecha())
                .categoria(req.getCategoria())
                .prioridad(req.getPrioridad())
                .build();
        return TareaResponse.desde(tareas.save(tarea));
    }

    @Transactional
    public TareaResponse actualizar(Long usuarioId, Long id, TareaRequest req) {
        validarFecha(req.getFecha());
        Tarea t = buscar(usuarioId, id);

        boolean cambiaCicloAlertas = !t.getFechaLimite().equals(req.getFecha())
                || !t.getPrioridad().equals(req.getPrioridad());

        t.setNombre(req.getNombre().trim());
        t.setDescripcion(req.getDescripcion().trim());
        t.setFechaLimite(req.getFecha());
        t.setCategoria(req.getCategoria());
        t.setPrioridad(req.getPrioridad());
        if (cambiaCicloAlertas) {
            t.reiniciarAlertas();
        }
        return TareaResponse.desde(t);
    }

    @Transactional
    public TareaResponse cambiarEstado(Long usuarioId, Long id, TareaEstadoRequest req) {
        Tarea t = buscar(usuarioId, id);
        boolean pasaACompletada = Tarea.COMPLETADA.equals(req.getEstado()) && !t.estaCompletada();
        boolean pasaAPendiente = Tarea.PENDIENTE.equals(req.getEstado()) && t.estaCompletada();

        if (pasaACompletada) {
            t.setEstado(Tarea.COMPLETADA);
            t.setCompletadaEn(Instant.now());
            estadisticaService.registrarTareaCompletada(usuarioId, +1);
        } else if (pasaAPendiente) {
            t.setEstado(Tarea.PENDIENTE);
            t.setCompletadaEn(null);
            t.reiniciarAlertas();
            estadisticaService.registrarTareaCompletada(usuarioId, -1);
        }
        return TareaResponse.desde(t);
    }

    @Transactional
    public void eliminar(Long usuarioId, Long id) {
        Tarea t = buscar(usuarioId, id);
        tareas.delete(t);
        estadisticaService.registrarTareaEliminada(usuarioId);
    }

    private Tarea buscar(Long usuarioId, Long id) {
        return tareas.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("La tarea no existe."));
    }

    private static void validarFecha(LocalDate fecha) {
        if (fecha.getYear() < 2020 || fecha.getYear() > 2099) {
            throw new SolicitudInvalidaException("La fecha límite debe estar entre los años 2020 y 2099.");
        }
    }
}
