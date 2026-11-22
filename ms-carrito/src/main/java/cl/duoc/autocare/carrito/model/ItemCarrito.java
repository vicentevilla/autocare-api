package cl.duoc.autocare.carrito.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Un producto dentro del carrito. Va EMBEBIDO dentro del documento Carrito (no es otra colección).
 * Guardamos una copia de nombre, precio e imagen para mostrar el carrito sin llamar a ms-productos.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemCarrito {
    private String productoId;
    private String nombre;
    private String imagen;
    private int precioUnitario;
    private int cantidad;
}
