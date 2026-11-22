package cl.duoc.autocare.usuarios.service;

import cl.duoc.autocare.usuarios.dto.AuthResponse;
import cl.duoc.autocare.usuarios.dto.LoginRequest;
import cl.duoc.autocare.usuarios.dto.RegistroRequest;
import cl.duoc.autocare.usuarios.dto.UsuarioResponse;
import cl.duoc.autocare.usuarios.model.Rol;
import cl.duoc.autocare.usuarios.model.Usuario;
import cl.duoc.autocare.usuarios.repository.UsuarioRepository;
import cl.duoc.autocare.usuarios.security.JwtUtil;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Lógica de registro e inicio de sesión. */
@Service
public class AuthService {
    private final UsuarioRepository repositorio;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UsuarioRepository repositorio, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.repositorio = repositorio;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    /** Registro público: siempre crea un CLIENTE (nadie puede registrarse como ADMIN). */
    public AuthResponse registrar(RegistroRequest req) {
        String email = UsuarioService.normalizarEmail(req.email());
        if (repositorio.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese email");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(req.nombre().trim());
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(req.password()));
        usuario.setTelefono(req.telefono());
        usuario.setDireccion(req.direccion());
        usuario.setRol(Rol.CLIENTE);
        usuario.setFechaRegistro(LocalDateTime.now());

        Usuario guardado = repositorio.save(usuario);
        return new AuthResponse(jwtUtil.generarToken(guardado), UsuarioResponse.desde(guardado));
    }

    /**
     * Login: busca por email y compara la contraseña con el hash BCrypt.
     * El mensaje de error es el mismo si falla el email o la clave (no revelamos cuál falló).
     */
    public AuthResponse login(LoginRequest req) {
        Usuario usuario = repositorio.findByEmail(UsuarioService.normalizarEmail(req.email()))
                .filter(u -> passwordEncoder.matches(req.password(), u.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Email o contraseña incorrectos"));

        return new AuthResponse(jwtUtil.generarToken(usuario), UsuarioResponse.desde(usuario));
    }
}
