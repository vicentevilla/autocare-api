package cl.duoc.autocare.usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Datos que envía el formulario de registro del frontend. Siempre crea un CLIENTE. */
public record RegistroRequest(
        @Schema(example = "Juan")
        @NotBlank(message = "El nombre es obligatorio") String nombre,

        @Schema(example = "Pérez Soto") String apellidos,

        @Schema(example = "juan@correo.cl")
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no es válido") String email,

        @Schema(example = "Clave1234", description = "Mínimo 8 caracteres, una mayúscula y un número")
        @NotBlank(message = "La contraseña es obligatoria")
        @Pattern(regexp = UsuarioRequest.REGLA_CLAVE,
                message = "La contraseña debe tener mínimo 8 caracteres, una mayúscula y un número")
        String password) {
}
