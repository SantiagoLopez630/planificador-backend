package com.example.planificador.repository;

import com.example.planificador.model.EstadisticaUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EstadisticaUsuarioRepository extends JpaRepository<EstadisticaUsuario, Long> {

    @Modifying
    @Query(value = "INSERT INTO estadisticas_usuario (usuario_id) VALUES (:usuarioId) ON CONFLICT (usuario_id) DO NOTHING",
            nativeQuery = true)
    void crearSiNoExiste(@Param("usuarioId") Long usuarioId);
}
