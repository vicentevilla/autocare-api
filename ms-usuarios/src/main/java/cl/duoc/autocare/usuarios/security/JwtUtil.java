package cl.duoc.autocare.usuarios.security;

import cl.duoc.autocare.usuarios.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Genera y valida tokens JWT.
 *
 * Un JWT tiene 3 partes: header.payload.firma
 *  - payload (claims): sub = email, id, nombre, rol, iat (emitido), exp (expira)
 *  - firma: HMAC-SHA256 con la clave secreta -> si alguien modifica el payload, la firma no calza.
 *
 * ms-usuarios es el ÚNICO que GENERA tokens. ms-productos y ms-carrito solo los VALIDAN
 * con la misma clave (jwt.secret), así no necesitan consultar a ms-usuarios en cada petición.
 */
@Component
public class JwtUtil {
    private final SecretKey clave;
    private final long expiracionMs;

    public JwtUtil(@Value("${jwt.secret}") String secreto,
                   @Value("${jwt.expiration-ms}") long expiracionMs) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.expiracionMs = expiracionMs;
    }

    public String generarToken(Usuario usuario) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(usuario.getEmail())
                .claim("id", usuario.getId())
                .claim("nombre", usuario.getNombre())
                .claim("rol", usuario.getRol().name())
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + expiracionMs))
                .signWith(clave)
                .compact();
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
