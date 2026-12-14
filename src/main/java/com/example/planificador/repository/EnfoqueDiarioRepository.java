package com.example.planificador.repository;

import com.example.planificador.model.EnfoqueDiario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EnfoqueDiarioRepository extends JpaRepository<EnfoqueDiario, Long> {

    @Modifying
    @Query(value = """
            INSERT INTO enfoque_diario (usuario_id, fecha, segundos)
            VALUES (:usuarioId, :fecha, :segundos)
            ON CONFLICT (usuario_id, fecha)
            DO UPDATE SET segundos = LEAST(86400, enfoque_diario.segundos + EXCLUDED.segundos)
            """, nativeQuery = true)
    void sumarSegundos(@Param("usuarioId") Long usuarioId,
                       @Param("fecha") LocalDate fecha,
                       @Param("segundos") int segundos);

    @Query("select e.segundos from EnfoqueDiario e where e.usuario.id = :usuarioId and e.fecha = :fecha")
    Optional<Integer> segundosDelDia(@Param("usuarioId") Long usuarioId, @Param("fecha") LocalDate fecha);

    @Query("""
            select coalesce(sum(e.segundos), 0) from EnfoqueDiario e
            where e.usuario.id = :usuarioId and e.fecha between :desde and :hasta
            """)
    long sumaEntre(@Param("usuarioId") Long usuarioId,
                   @Param("desde") LocalDate desde,
                   @Param("hasta") LocalDate hasta);

    @Query("""
            select u.id as usuarioId, u.nombre as nombre, u.avatarUrl as avatarUrl, sum(e.segundos) as segundos
            from EnfoqueDiario e
            join e.usuario u
            where e.fecha between :desde and :hasta
              and u.mostrarEnRanking = true
            group by u.id, u.nombre, u.avatarUrl
            having sum(e.segundos) > 0
            order by sum(e.segundos) desc, u.nombre asc, u.id asc
            """)
    List<RankingFila> ranking(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);
}
