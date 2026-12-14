package com.example.planificador.repository;

import com.example.planificador.model.Tarea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TareaRepository extends JpaRepository<Tarea, Long> {

    List<Tarea> findByUsuarioIdOrderByFechaLimiteAscIdAsc(Long usuarioId);

    Optional<Tarea> findByIdAndUsuarioId(Long id, Long usuarioId);

    long countByUsuarioIdAndEstado(Long usuarioId, String estado);

    @Query("""
            select t from Tarea t
            join fetch t.usuario u
            where t.estado = 'Pendiente'
              and u.alertasCorreo = true
              and t.fechaLimite between :desde and :hasta
            order by u.id, t.fechaLimite, t.id
            """)
    List<Tarea> candidatasAAlertar(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    @Modifying
    @Transactional
    @Query("""
            update Tarea t
               set t.ultimaAlertaEn = :ahora,
                   t.alertasEnviadas = t.alertasEnviadas + 1
             where t.id in :ids
            """)
    int marcarAlertadas(@Param("ids") Collection<Long> ids, @Param("ahora") Instant ahora);
}
