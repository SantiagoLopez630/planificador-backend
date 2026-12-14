package com.example.planificador.dto;

import com.example.planificador.model.Usuario;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioDto {
    private Long id;
    private String nombre;
    private String email;
    private String avatarUrl;
    private boolean alertasCorreo;
    private boolean mostrarEnRanking;
    private String zonaHoraria;

    public static UsuarioDto desde(Usuario u) {
        return UsuarioDto.builder()
                .id(u.getId())
                .nombre(u.getNombre())
                .email(u.getEmail())
                .avatarUrl(u.getAvatarUrl())
                .alertasCorreo(u.isAlertasCorreo())
                .mostrarEnRanking(u.isMostrarEnRanking())
                .zonaHoraria(u.getZonaHoraria())
                .build();
    }
}
