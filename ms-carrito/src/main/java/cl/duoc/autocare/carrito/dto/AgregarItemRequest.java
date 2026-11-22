package cl.duoc.autocare.carrito.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** El frontend solo manda QUÉ producto y CUÁNTOS. El precio lo decide el backend (no se confía en el cliente). */
public record AgregarItemRequest(
        @Schema(description = "Id del producto en ms-productos", example = "6740f1c2a9b8e21d4c3f0a11")
        @NotBlank(message = "El productoId es obligatorio") String productoId,

        @Schema(example = "1")
        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad mínima es 1") Integer cantidad) {
}
