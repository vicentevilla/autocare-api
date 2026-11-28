package cl.duoc.autocare.carrito.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Los campos de ms-productos que le importan al carrito. El resto del JSON se ignora. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductoDTO(String id, String nombre, int precio, Integer precioOferta, int stock, String imagen) {

    /** Precio que se cobra: el de oferta si existe; si no, el normal. */
    public int precioFinal() {
        return precioOferta != null ? precioOferta : precio;
    }
}
