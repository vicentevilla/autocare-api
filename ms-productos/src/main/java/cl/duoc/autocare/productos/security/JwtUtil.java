package cl.duoc.autocare.productos.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Este microservicio NO genera tokens (eso lo hace ms-usuarios), solo los VALIDA.
 * Usa la misma clave secreta (jwt.secret): si la firma calza, el token es auténtico
 * y podemos confiar en el email y el rol que trae, sin preguntarle a ms-usuarios.
 */
@Component
public class JwtUtil {
    private final SecretKey clave;

    public JwtUtil(@Value("${jwt.secret}") String secreto) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
    }

    /** Devuelve los datos del token si la firma y la fecha son válidas. Si no, lanza JwtException. */
    public Claims validar(String token) {
        return Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
