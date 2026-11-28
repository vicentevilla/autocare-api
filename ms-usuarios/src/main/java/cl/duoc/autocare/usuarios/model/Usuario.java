package cl.duoc.autocare.usuarios.model;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Documento de la colección "usuarios".
 * La contraseña NUNCA se guarda en texto plano: se guarda el hash BCrypt.
 * Esta clase nunca se devuelve directo al frontend (se usa UsuarioResponse).
 */
@Getter
@Setter
@NoArgsConstructor
@Document(collection = "usuarios")
public class Usuario {
    @Id
    private String id;          // Mongo genera el ObjectId y lo guarda como texto
    private String nombre;
    private String apellidos;
    private String email;
    private String password;    // hash BCrypt
    private Rol rol;
    // Dirección de despacho (la usa el checkout del frontend)
    private String calle;
    private String depto;
    private String region;
    private String comuna;
    private LocalDateTime fechaRegistro;
}
