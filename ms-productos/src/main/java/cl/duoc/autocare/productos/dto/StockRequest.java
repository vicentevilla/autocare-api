package cl.duoc.autocare.productos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Unidades a descontar del stock cuando se confirma una compra. */
public record StockRequest(
        @Schema(example = "2")
        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad mínima es 1") Integer cantidad) {
}
