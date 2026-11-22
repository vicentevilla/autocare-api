package cl.duoc.autocare.carrito.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Nueva cantidad para un producto que ya está en el carrito. */
public record CantidadRequest(
        @Schema(example = "3")
        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad mínima es 1 (para quitar el producto usa DELETE)") Integer cantidad) {
}
