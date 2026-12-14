package com.example.planificador.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorRespuesta {
    @Builder.Default
    private Instant timestamp = Instant.now();
    private int status;
    private String error;
    private String mensaje;
    private Map<String, String> errores;
}
