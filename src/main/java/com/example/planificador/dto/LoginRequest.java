package com.example.planificador.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LoginRequest {

    @NotBlank(message = "El correo es obligatorio.")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria.")
    @Size(max = 72, message = "Contraseña demasiado larga.")
    private String password;
}
