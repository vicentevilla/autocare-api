package cl.duoc.autocare.productos.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Documento de la colección "productos".
 * La imagen es una URL (no un archivo local): el frontend solo hace <img src={producto.imagen} />.
 */
@Getter
@Setter
@NoArgsConstructor
@Document(collection = "productos")
public class Producto {
    @Id
    @Schema(description = "Id generado por MongoDB", example = "6740f1c2a9b8e21d4c3f0a11")
    private String id;

    @Schema(example = "Aceite Castrol GTX 20W-50 4L")
    private String nombre;

    @Schema(example = "Aceite mineral para motores bencineros con alto kilometraje.")
    private String descripcion;

    @Schema(description = "aceites, detailing, electricidad o accesorios", example = "aceites")
    private String categoria;

    @Schema(example = "Castrol")
    private String marca;

    @Schema(description = "Precio en pesos chilenos (CLP)", example = "28990")
    private int precio;

    @Schema(description = "Precio rebajado en CLP. null = sin oferta", example = "13990", nullable = true)
    private Integer precioOferta;

    @Schema(description = "Unidades disponibles", example = "25")
    private int stock;

    @Schema(description = "URL de la imagen", example = "https://placehold.co/600x400?text=Castrol+GTX")
    private String imagen;

    public Producto(String nombre, String descripcion, String categoria, String marca,
                    int precio, Integer precioOferta, int stock, String imagen) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.marca = marca;
        this.precio = precio;
        this.precioOferta = precioOferta;
        this.stock = stock;
        this.imagen = imagen;
    }
}
