package cl.duoc.autocare.productos.service;

import cl.duoc.autocare.productos.dto.ProductoRequest;
import cl.duoc.autocare.productos.model.Producto;
import cl.duoc.autocare.productos.repository.ProductoRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductoService {
    private final ProductoRepository repositorio;

    public ProductoService(ProductoRepository repositorio) {
        this.repositorio = repositorio;
    }

    /** Sin categoría -> todo el catálogo. Con categoría -> solo esa (sin importar mayúsculas). */
    public List<Producto> listar(String categoria) {
        if (categoria == null || categoria.isBlank()) {
            return repositorio.findAll(Sort.by("categoria", "nombre"));
        }
        return repositorio.findByCategoriaOrderByNombreAsc(categoria.trim().toLowerCase());
    }

    public List<String> categorias() {
        return repositorio.findAll().stream()
                .map(Producto::getCategoria)
                .distinct()
                .sorted()
                .toList();
    }

    public Producto obtener(String id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    public Producto crear(ProductoRequest req) {
        validarOferta(req);
        Producto producto = new Producto();
        copiarDatos(req, producto);
        return repositorio.save(producto);
    }

    public Producto actualizar(String id, ProductoRequest req) {
        validarOferta(req);
        Producto producto = obtener(id);   // 404 si no existe
        copiarDatos(req, producto);
        return repositorio.save(producto);
    }

    public void eliminar(String id) {
        repositorio.delete(obtener(id));
    }

    /**
     * Se llama al confirmar una compra (desde ms-carrito).
     * Regla: nunca se puede dejar el stock en negativo -> 409 si no alcanza.
     */
    public Producto descontarStock(String id, int cantidad) {
        Producto producto = obtener(id);
        if (producto.getStock() < cantidad) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Stock insuficiente para \"" + producto.getNombre() + "\". Disponible: " + producto.getStock());
        }
        producto.setStock(producto.getStock() - cantidad);
        return repositorio.save(producto);
    }

    /** Regla de negocio: una oferta tiene que ser más barata que el precio normal. */
    private void validarOferta(ProductoRequest req) {
        if (req.precioOferta() != null && req.precioOferta() >= req.precio()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El precio de oferta debe ser menor que el precio normal");
        }
    }

    private void copiarDatos(ProductoRequest req, Producto p) {
        p.setNombre(req.nombre().trim());
        p.setDescripcion(req.descripcion());
        p.setCategoria(req.categoria().trim().toLowerCase());
        p.setMarca(req.marca());
        p.setPrecio(req.precio());
        p.setPrecioOferta(req.precioOferta());
        p.setStock(req.stock());
        p.setImagen(req.imagen().trim());
    }
}
