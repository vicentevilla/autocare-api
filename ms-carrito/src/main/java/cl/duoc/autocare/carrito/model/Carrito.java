package cl.duoc.autocare.carrito.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Documento de la colección "carritos". Hay UN carrito por usuario.
 * Ejemplo en Mongo:
 * { _id, usuarioEmail: "cliente@autocare.cl",
 *   items: [ { productoId, nombre, imagen, precioUnitario, cantidad } ],
 *   fechaActualizacion }
 */
@Getter
@Setter
@NoArgsConstructor
@Document(collection = "carritos")
public class Carrito {
    @Id
    private String id;
    private String usuarioEmail;   // dueño del carrito (viene del token JWT)
    private List<ItemCarrito> items = new ArrayList<>();
    private LocalDateTime fechaActualizacion;

    public Carrito(String usuarioEmail) {
        this.usuarioEmail = usuarioEmail;
    }
}
