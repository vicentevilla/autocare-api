package cl.duoc.autocare.usuarios.config;

import cl.duoc.autocare.usuarios.model.Rol;
import cl.duoc.autocare.usuarios.model.Usuario;
import cl.duoc.autocare.usuarios.repository.UsuarioRepository;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Al arrancar, crea un ADMIN y un CLIENTE de prueba si todavía no existen.
 * (Se crean por código porque la contraseña debe guardarse como hash BCrypt.)
 */
@Component
public class DataLoader implements CommandLineRunner {
    private final UsuarioRepository repositorio;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(UsuarioRepository repositorio, PasswordEncoder passwordEncoder) {
        this.repositorio = repositorio;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        crearSiNoExiste("Admin", "AutoCare", "admin@autocare.cl", "Admin123!", Rol.ADMIN);
        crearSiNoExiste("Camila", "Rojas", "cliente@autocare.cl", "Cliente123!", Rol.CLIENTE);
    }

    private void crearSiNoExiste(String nombre, String apellidos, String email, String clave, Rol rol) {
        if (repositorio.existsByEmail(email)) {
            return;
        }
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setApellidos(apellidos);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(clave));
        u.setRol(rol);
        u.setFechaRegistro(LocalDateTime.now());
        repositorio.save(u);
        System.out.println(">> Usuario de prueba creado: " + email + " / " + clave + " (" + rol + ")");
    }
}
