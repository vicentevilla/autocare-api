package cl.duoc.autocare.productos.repository;

import cl.duoc.autocare.productos.model.Producto;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProductoRepository extends MongoRepository<Producto, String> {
    // db.productos.find({ categoria: ? }).sort({ nombre: 1 })
    List<Producto> findByCategoriaOrderByNombreAsc(String categoria);
}
