package com.example.planificador.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "tareas")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@ToString(onlyExplicitlyIncluded = true)
public class Tarea {

    public static final String PENDIENTE = "Pendiente";
    public static final String COMPLETADA = "Completada";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, updatable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 150)
    @ToString.Include
    private String nombre;

    @Column(nullable = false, length = 1000)
    private String descripcion;

    @Column(name = "fecha_limite", nullable = false)
    @ToString.Include
    private LocalDate fechaLimite;

    @Column(nullable = false, length = 12)
    @Builder.Default
    @ToString.Include
    private String estado = PENDIENTE;

    @Column(nullable = false, length = 20)
    private String categoria;

    @Column(nullable = false, length = 10)
    private String prioridad;

    @Column(name = "completada_en")
    private Instant completadaEn;

    @Column(name = "ultima_alerta_en")
    private Instant ultimaAlertaEn;

    @Column(name = "alertas_enviadas", nullable = false)
    @Builder.Default
    private int alertasEnviadas = 0;

    @CreationTimestamp
    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    @UpdateTimestamp
    @Column(name = "actualizado_en", nullable = false)
    private Instant actualizadoEn;

    public boolean estaCompletada() {
        return COMPLETADA.equals(estado);
    }

    public void reiniciarAlertas() {
        this.ultimaAlertaEn = null;
        this.alertasEnviadas = 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Tarea otra)) {
            return false;
        }
        return id != null && id.equals(otra.getId());
    }

    @Override
    public int hashCode() {
        return Tarea.class.hashCode();
    }
}
