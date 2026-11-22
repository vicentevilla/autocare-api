package cl.duoc.autocare.usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos que envía el formulario de registro del frontend. Siempre crea un CLIENTE. */
public record RegistroRequest(
        @Schema(example = "Juan Pérez")
        @NotBlank(message = "El nombre es obligatorio") String nombre,

        @Schema(example = "juan@correo.cl")
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no es válido") String email,

        @Schema(example = "Clave123")
        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres") String password,

        @Schema(example = "+56912345678") String telefono,
        @Schema(example = "Av. Siempre Viva 742, Santiago") String direccion) {
}
