package com.example.planificador.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "estadisticas_usuario")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString
public class EstadisticaUsuario {

    @Id
    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(name = "segundos_enfoque_total", nullable = false)
    private long segundosEnfoqueTotal;

    @Column(name = "dias_accedidos", nullable = false)
    private int diasAccedidos;

    @Column(name = "racha_dias", nullable = false)
    private int rachaDias;

    @Column(name = "racha_maxima", nullable = false)
    private int rachaMaxima;

    @Column(name = "ultimo_dia_acceso")
    private LocalDate ultimoDiaAcceso;

    @Column(name = "tareas_completadas", nullable = false)
    private int tareasCompletadas;

    @Column(name = "tareas_eliminadas", nullable = false)
    private int tareasEliminadas;

    @UpdateTimestamp
    @Column(name = "actualizado_en", nullable = false)
    private Instant actualizadoEn;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof EstadisticaUsuario otra)) {
            return false;
        }
        return usuarioId != null && usuarioId.equals(otra.getUsuarioId());
    }

    @Override
    public int hashCode() {
        return EstadisticaUsuario.class.hashCode();
    }
}
