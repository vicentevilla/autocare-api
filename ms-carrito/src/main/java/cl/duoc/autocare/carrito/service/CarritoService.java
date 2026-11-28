package cl.duoc.autocare.carrito.service;

import cl.duoc.autocare.carrito.client.ProductoClient;
import cl.duoc.autocare.carrito.client.ProductoDTO;
import cl.duoc.autocare.carrito.dto.AgregarItemRequest;
import cl.duoc.autocare.carrito.dto.CarritoResponse;
import cl.duoc.autocare.carrito.model.Carrito;
import cl.duoc.autocare.carrito.model.ItemCarrito;
import cl.duoc.autocare.carrito.repository.CarritoRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Reglas de negocio del carrito:
 *  - Cada usuario tiene un solo carrito (identificado por el email del token).
 *  - Si agregas un producto que ya está, se SUMA la cantidad (no se duplica la línea).
 *  - Nunca puedes tener más unidades que el stock disponible.
 *  - El precio siempre se toma de ms-productos (el frontend no puede inventar precios).
 *    Si el producto tiene precio de oferta, se cobra ese.
 */
@Service
public class CarritoService {
    private final CarritoRepository repositorio;
    private final ProductoClient productoClient;

    public CarritoService(CarritoRepository repositorio, ProductoClient productoClient) {
        this.repositorio = repositorio;
        this.productoClient = productoClient;
    }

    public CarritoResponse obtener(String email) {
        return CarritoResponse.desde(buscarOCrear(email));
    }

    public CarritoResponse agregar(String email, AgregarItemRequest req) {
        ProductoDTO producto = productoClient.obtener(req.productoId());   // 404 / 503 si falla
        Carrito carrito = buscarOCrear(email);
        Optional<ItemCarrito> existente = buscarItem(carrito, producto.id());

        int nuevaCantidad = existente.map(ItemCarrito::getCantidad).orElse(0) + req.cantidad();
        validarStock(producto, nuevaCantidad);

        if (existente.isPresent()) {
            ItemCarrito item = existente.get();
            item.setCantidad(nuevaCantidad);
            actualizarDatos(item, producto);
        } else {
            carrito.getItems().add(new ItemCarrito(producto.id(), producto.nombre(), producto.imagen(),
                    producto.precioFinal(), nuevaCantidad));
        }
        return guardar(carrito);
    }

    public CarritoResponse cambiarCantidad(String email, String productoId, int cantidad) {
        Carrito carrito = buscarExistente(email);
        ItemCarrito item = buscarItem(carrito, productoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ese producto no está en tu carrito"));

        ProductoDTO producto = productoClient.obtener(productoId);
        validarStock(producto, cantidad);
        item.setCantidad(cantidad);
        actualizarDatos(item, producto);
        return guardar(carrito);
    }

    public CarritoResponse quitar(String email, String productoId) {
        Carrito carrito = buscarExistente(email);
        boolean quitado = carrito.getItems().removeIf(i -> i.getProductoId().equals(productoId));
        if (!quitado) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ese producto no está en tu carrito");
        }
        return guardar(carrito);
    }

    public void vaciar(String email) {
        repositorio.deleteByUsuarioEmail(email);
    }

    /**
     * Confirma la compra:
     *  1. Revisa que haya stock de TODO antes de tocar nada (si falta algo, no se descuenta nada).
     *  2. Descuenta el stock de cada producto en ms-productos.
     *  3. Vacía el carrito y devuelve el detalle de lo comprado (con precios actualizados).
     */
    public CarritoResponse checkout(String email, String authorization) {
        Carrito carrito = buscarExistente(email);
        if (carrito.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tu carrito está vacío");
        }

        for (ItemCarrito item : carrito.getItems()) {
            ProductoDTO producto = productoClient.obtener(item.getProductoId());
            validarStock(producto, item.getCantidad());
            actualizarDatos(item, producto);
        }
        for (ItemCarrito item : carrito.getItems()) {
            productoClient.descontarStock(item.getProductoId(), item.getCantidad(), authorization);
        }

        CarritoResponse comprado = CarritoResponse.desde(carrito);
        repositorio.deleteByUsuarioEmail(email);
        return comprado;
    }

    // ---------- métodos de apoyo ----------

    /** Si el usuario aún no tiene carrito, se crea uno vacío en memoria (se guarda al agregar algo). */
    private Carrito buscarOCrear(String email) {
        return repositorio.findByUsuarioEmail(email).orElseGet(() -> new Carrito(email));
    }

    private Carrito buscarExistente(String email) {
        return repositorio.findByUsuarioEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tu carrito está vacío"));
    }

    private Optional<ItemCarrito> buscarItem(Carrito carrito, String productoId) {
        return carrito.getItems().stream()
                .filter(i -> i.getProductoId().equals(productoId))
                .findFirst();
    }

    private void validarStock(ProductoDTO producto, int cantidadDeseada) {
        if (cantidadDeseada > producto.stock()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Stock insuficiente para \"" + producto.nombre() + "\". Disponible: " + producto.stock());
        }
    }

    /** Refresca nombre, imagen y precio por si el admin los cambió. */
    private void actualizarDatos(ItemCarrito item, ProductoDTO producto) {
        item.setNombre(producto.nombre());
        item.setImagen(producto.imagen());
        item.setPrecioUnitario(producto.precioFinal());
    }

    private CarritoResponse guardar(Carrito carrito) {
        carrito.setFechaActualizacion(LocalDateTime.now());
        return CarritoResponse.desde(repositorio.save(carrito));
    }
}
