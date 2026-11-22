package cl.duoc.autocare.usuarios.dto;

import cl.duoc.autocare.usuarios.model.Rol;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Usado por el ADMIN para crear o editar usuarios (puede elegir el rol).
 * Al editar, si password viene vacío se mantiene la contraseña actual.
 */
public record UsuarioRequest(
        @Schema(example = "María Soto")
        @NotBlank(message = "El nombre es obligatorio") String nombre,

        @Schema(example = "maria@autocare.cl")
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no es válido") String email,

        @Schema(example = "Clave123", description = "Obligatoria al crear. Opcional al editar.")
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres") String password,

        @Schema(example = "+56987654321") String telefono,
        @Schema(example = "Los Leones 123, Providencia") String direccion,

        @Schema(example = "CLIENTE")
        @NotNull(message = "El rol es obligatorio (ADMIN o CLIENTE)") Rol rol) {
}
