package cl.duoc.autocare.usuarios.repository;

import cl.duoc.autocare.usuarios.model.Usuario;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Spring Data genera la implementación a partir del nombre de los métodos.
 * findByEmail -> db.usuarios.findOne({ email: ? })
 */
public interface UsuarioRepository extends MongoRepository<Usuario, String> {
    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);
}
