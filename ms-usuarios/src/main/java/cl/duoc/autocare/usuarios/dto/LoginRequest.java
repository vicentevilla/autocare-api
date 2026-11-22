package cl.duoc.autocare.usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Schema(example = "admin@autocare.cl")
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no es válido") String email,

        @Schema(example = "Admin123!")
        @NotBlank(message = "La contraseña es obligatoria") String password) {
}
