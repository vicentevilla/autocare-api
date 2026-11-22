package cl.duoc.autocare.productos.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Se ejecuta en CADA petición, antes de llegar al controlador.
 * 1. Lee el header  Authorization: Bearer <token>
 * 2. Si el token es válido, le dice a Spring Security quién es el usuario y su rol.
 * 3. Si no hay token o es inválido, la petición sigue "anónima": las rutas protegidas responderán 401.
 */
public class JwtFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;

    public JwtFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                Claims claims = jwtUtil.validar(token);
                String rol = claims.get("rol", String.class);
                // Spring Security espera los roles con el prefijo "ROLE_" -> hasRole("ADMIN") busca "ROLE_ADMIN"
                var autenticacion = new UsernamePasswordAuthenticationToken(
                        claims.getSubject(), null, List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
                SecurityContextHolder.getContext().setAuthentication(autenticacion);
            } catch (JwtException | IllegalArgumentException e) {
                // Token alterado, mal formado o expirado: no autenticamos.
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
