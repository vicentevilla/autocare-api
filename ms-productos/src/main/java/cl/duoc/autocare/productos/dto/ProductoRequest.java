package cl.duoc.autocare.productos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** Datos que envía el ADMIN para crear o editar un producto. */
public record ProductoRequest(
        @Schema(example = "Aceite Castrol GTX 20W-50 4L")
        @NotBlank(message = "El nombre es obligatorio") String nombre,

        @Schema(example = "Aceite mineral para motores con alto kilometraje.") String descripcion,

        @Schema(example = "aceites")
        @NotBlank(message = "La categoría es obligatoria") String categoria,

        @Schema(example = "Castrol") String marca,

        @Schema(example = "28990")
        @NotNull(message = "El precio es obligatorio")
        @Min(value = 0, message = "El precio no puede ser negativo") Integer precio,

        @Schema(example = "13990", description = "Opcional. Debe ser menor que el precio normal.")
        @Min(value = 1, message = "El precio de oferta debe ser mayor a 0") Integer precioOferta,

        @Schema(example = "25")
        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo") Integer stock,

        @Schema(example = "https://placehold.co/600x400?text=Castrol+GTX")
        @NotBlank(message = "La imagen es obligatoria")
        @Pattern(regexp = "^https?://.+", message = "La imagen debe ser una URL que empiece con http:// o https://")
        String imagen) {
}
