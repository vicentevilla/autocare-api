package cl.duoc.autocare.usuarios.dto;

import cl.duoc.autocare.usuarios.model.Rol;
import cl.duoc.autocare.usuarios.model.Usuario;
import java.time.LocalDateTime;

/** Lo que el frontend puede ver de un usuario (SIN la contraseña). */
public record UsuarioResponse(
        String id,
        String nombre,
        String email,
        Rol rol,
        String telefono,
        String direccion,
        LocalDateTime fechaRegistro) {

    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getRol(),
                u.getTelefono(), u.getDireccion(), u.getFechaRegistro());
    }
}
