package cl.duoc.autocare.usuarios.service;

import cl.duoc.autocare.usuarios.dto.UsuarioRequest;
import cl.duoc.autocare.usuarios.dto.UsuarioResponse;
import cl.duoc.autocare.usuarios.model.Usuario;
import cl.duoc.autocare.usuarios.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** CRUD de usuarios (lo usa el ADMIN) y consulta del perfil propio. */
@Service
public class UsuarioService {
    private final UsuarioRepository repositorio;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repositorio, PasswordEncoder passwordEncoder) {
        this.repositorio = repositorio;
        this.passwordEncoder = passwordEncoder;
    }

    /** "  Juan@Correo.CL " y "juan@correo.cl" son el mismo usuario. */
    static String normalizarEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    public List<UsuarioResponse> listar() {
        return repositorio.findAll().stream().map(UsuarioResponse::desde).toList();
    }

    public UsuarioResponse obtener(String id) {
        return UsuarioResponse.desde(buscar(id));
    }

    public UsuarioResponse obtenerPorEmail(String email) {
        return repositorio.findByEmail(normalizarEmail(email))
                .map(UsuarioResponse::desde)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    public UsuarioResponse crear(UsuarioRequest req) {
        if (req.password() == null || req.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña es obligatoria al crear un usuario");
        }
        String email = normalizarEmail(req.email());
        if (repositorio.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese email");
        }
        Usuario usuario = new Usuario();
        copiarDatos(req, usuario);
        usuario.setPassword(passwordEncoder.encode(req.password()));
        usuario.setFechaRegistro(LocalDateTime.now());
        return UsuarioResponse.desde(repositorio.save(usuario));
    }

    public UsuarioResponse actualizar(String id, UsuarioRequest req) {
        Usuario usuario = buscar(id);
        String nuevoEmail = normalizarEmail(req.email());
        // Si cambia el email, el nuevo no puede pertenecer a otro usuario
        if (!nuevoEmail.equals(usuario.getEmail()) && repositorio.existsByEmail(nuevoEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese email");
        }
        copiarDatos(req, usuario);
        // La contraseña solo cambia si se envía una nueva
        if (req.password() != null && !req.password().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(req.password()));
        }
        return UsuarioResponse.desde(repositorio.save(usuario));
    }

    /** Regla de negocio: un admin no puede eliminar su propia cuenta (evita quedarse sin admin). */
    public void eliminar(String id, String emailSolicitante) {
        Usuario usuario = buscar(id);
        if (usuario.getEmail().equals(normalizarEmail(emailSolicitante))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No puedes eliminar tu propia cuenta");
        }
        repositorio.delete(usuario);
    }

    private Usuario buscar(String id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private void copiarDatos(UsuarioRequest req, Usuario usuario) {
        usuario.setNombre(req.nombre().trim());
        usuario.setApellidos(req.apellidos());
        usuario.setEmail(normalizarEmail(req.email()));
        usuario.setRol(req.rol());
        usuario.setCalle(req.calle());
        usuario.setDepto(req.depto());
        usuario.setRegion(req.region());
        usuario.setComuna(req.comuna());
    }
}
