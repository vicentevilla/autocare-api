package cl.duoc.autocare.usuarios.dto;

import cl.duoc.autocare.usuarios.model.Rol;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Usado por el ADMIN para crear o editar usuarios (puede elegir el rol).
 * Al editar, si password viene vacío se mantiene la contraseña actual.
 */
public record UsuarioRequest(
        @Schema(example = "María")
        @NotBlank(message = "El nombre es obligatorio") String nombre,

        @Schema(example = "Soto Rojas") String apellidos,

        @Schema(example = "maria@autocare.cl")
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no es válido") String email,

        @Schema(example = "Clave1234", description = "Obligatoria al crear. Opcional al editar (vacía = no cambia).")
        @Pattern(regexp = "^$|" + REGLA_CLAVE,
                message = "La contraseña debe tener mínimo 8 caracteres, una mayúscula y un número")
        String password,

        @Schema(example = "CLIENTE")
        @NotNull(message = "El rol es obligatorio (ADMIN o CLIENTE)") Rol rol,

        @Schema(example = "Av. Los Leones 1234") String calle,
        @Schema(example = "502") String depto,
        @Schema(example = "Región Metropolitana") String region,
        @Schema(example = "Providencia") String comuna) {

    /** Misma regla que el frontend (utils/validaciones.js): 8+ caracteres, 1 mayúscula y 1 número. */
    public static final String REGLA_CLAVE = "^(?=.*[A-Z])(?=.*\\d).{8,}$";
}
