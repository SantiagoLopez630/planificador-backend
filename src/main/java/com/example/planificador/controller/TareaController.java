package com.example.planificador.controller;

import com.example.planificador.dto.TareaEstadoRequest;
import com.example.planificador.dto.TareaRequest;
import com.example.planificador.dto.TareaResponse;
import com.example.planificador.security.UsuarioAutenticado;
import com.example.planificador.service.TareaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tareas")
@RequiredArgsConstructor
@Tag(name = "Tareas", description = "CRUD de las tareas del usuario autenticado.")
public class TareaController {

    private final TareaService tareaService;

    @GetMapping
    @Operation(summary = "Listar mis tareas")
    public List<TareaResponse> listar(@AuthenticationPrincipal UsuarioAutenticado actual) {
        return tareaService.listar(actual.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear una tarea")
    public TareaResponse crear(@AuthenticationPrincipal UsuarioAutenticado actual,
                               @Valid @RequestBody TareaRequest req) {
        return tareaService.crear(actual.id(), req);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar una tarea")
    public TareaResponse actualizar(@AuthenticationPrincipal UsuarioAutenticado actual,
                                    @PathVariable Long id,
                                    @Valid @RequestBody TareaRequest req) {
        return tareaService.actualizar(actual.id(), id, req);
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Completar o reabrir una tarea", description = "estado = Pendiente | Completada")
    public TareaResponse cambiarEstado(@AuthenticationPrincipal UsuarioAutenticado actual,
                                       @PathVariable Long id,
                                       @Valid @RequestBody TareaEstadoRequest req) {
        return tareaService.cambiarEstado(actual.id(), id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar una tarea")
    public void eliminar(@AuthenticationPrincipal UsuarioAutenticado actual, @PathVariable Long id) {
        tareaService.eliminar(actual.id(), id);
    }
}
