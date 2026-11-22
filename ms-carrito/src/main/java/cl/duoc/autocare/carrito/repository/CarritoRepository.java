package cl.duoc.autocare.carrito.repository;

import cl.duoc.autocare.carrito.model.Carrito;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CarritoRepository extends MongoRepository<Carrito, String> {
    Optional<Carrito> findByUsuarioEmail(String usuarioEmail);

    void deleteByUsuarioEmail(String usuarioEmail);
}
