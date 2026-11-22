package cl.duoc.autocare.carrito.dto;

import cl.duoc.autocare.carrito.model.Carrito;
import cl.duoc.autocare.carrito.model.ItemCarrito;
import java.util.List;

/**
 * Lo que recibe el frontend: los items con su subtotal, la cantidad total de unidades y el total en CLP.
 * Los totales se CALCULAN aquí (no se guardan en Mongo), así nunca quedan desactualizados.
 */
public record CarritoResponse(
        String usuarioEmail,
        List<Item> items,
        int cantidadTotal,
        int total) {

    public record Item(String productoId, String nombre, String imagen,
                       int precioUnitario, int cantidad, int subtotal) {
    }

    public static CarritoResponse desde(Carrito carrito) {
        List<Item> items = carrito.getItems().stream()
                .map(CarritoResponse::item)
                .toList();
        int cantidadTotal = items.stream().mapToInt(Item::cantidad).sum();
        int total = items.stream().mapToInt(Item::subtotal).sum();
        return new CarritoResponse(carrito.getUsuarioEmail(), items, cantidadTotal, total);
    }

    private static Item item(ItemCarrito i) {
        return new Item(i.getProductoId(), i.getNombre(), i.getImagen(),
                i.getPrecioUnitario(), i.getCantidad(), i.getPrecioUnitario() * i.getCantidad());
    }
}
