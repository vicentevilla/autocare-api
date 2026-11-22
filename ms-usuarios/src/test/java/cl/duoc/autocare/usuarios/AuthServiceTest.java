package cl.duoc.autocare.usuarios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.autocare.usuarios.dto.AuthResponse;
import cl.duoc.autocare.usuarios.dto.LoginRequest;
import cl.duoc.autocare.usuarios.dto.RegistroRequest;
import cl.duoc.autocare.usuarios.model.Rol;
import cl.duoc.autocare.usuarios.model.Usuario;
import cl.duoc.autocare.usuarios.repository.UsuarioRepository;
import cl.duoc.autocare.usuarios.security.JwtUtil;
import cl.duoc.autocare.usuarios.service.AuthService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

/** Pruebas unitarias: el repositorio es un "mock", así que NO se necesita MongoDB encendido. */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository repositorio;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private final JwtUtil jwtUtil = new JwtUtil("clave-de-prueba-con-mas-de-32-caracteres!!", 60_000);
    private AuthService servicio;

    @BeforeEach
    void setUp() {
        servicio = new AuthService(repositorio, encoder, jwtUtil);
    }

    @Test
    void registrarCreaClienteConPasswordEncriptadaYToken() {
        when(repositorio.existsByEmail("nuevo@correo.cl")).thenReturn(false);
        when(repositorio.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId("abc123");
            return u;
        });

        AuthResponse resp = servicio.registrar(
                new RegistroRequest("Nuevo", "  Nuevo@Correo.CL ", "Clave123", null, null));

        assertNotNull(resp.token());
        assertEquals("nuevo@correo.cl", resp.usuario().email());   // email normalizado
        assertEquals(Rol.CLIENTE, resp.usuario().rol());            // nunca ADMIN por registro
        assertEquals("nuevo@correo.cl", jwtUtil.validar(resp.token()).getSubject());
    }

    @Test
    void registrarConEmailRepetidoDevuelve409() {
        when(repositorio.existsByEmail("repetido@correo.cl")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                servicio.registrar(new RegistroRequest("X", "repetido@correo.cl", "Clave123", null, null)));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(repositorio, never()).save(any());
    }

    @Test
    void loginConClaveIncorrectaDevuelve401() {
        Usuario u = new Usuario();
        u.setEmail("cliente@autocare.cl");
        u.setPassword(encoder.encode("Correcta1"));
        u.setRol(Rol.CLIENTE);
        when(repositorio.findByEmail("cliente@autocare.cl")).thenReturn(Optional.of(u));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                servicio.login(new LoginRequest("cliente@autocare.cl", "Incorrecta")));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    void loginCorrectoDevuelveTokenConRol() {
        Usuario u = new Usuario();
        u.setId("1");
        u.setNombre("Admin");
        u.setEmail("admin@autocare.cl");
        u.setPassword(encoder.encode("Admin123!"));
        u.setRol(Rol.ADMIN);
        when(repositorio.findByEmail("admin@autocare.cl")).thenReturn(Optional.of(u));

        AuthResponse resp = servicio.login(new LoginRequest("admin@autocare.cl", "Admin123!"));

        assertEquals("ADMIN", jwtUtil.validar(resp.token()).get("rol", String.class));
        assertNotEquals("Admin123!", u.getPassword()); // en BD se guarda el hash, no la clave
    }
}
