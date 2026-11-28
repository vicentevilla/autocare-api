package cl.duoc.autocare.usuarios.dto;

import cl.duoc.autocare.usuarios.model.Rol;
import cl.duoc.autocare.usuarios.model.Usuario;
import java.time.LocalDateTime;

/** Lo que el frontend puede ver de un usuario (SIN la contraseña). */
public record UsuarioResponse(
        String id,
        String nombre,
        String apellidos,
        String email,
        Rol rol,
        String calle,
        String depto,
        String region,
        String comuna,
        LocalDateTime fechaRegistro) {

    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getApellidos(), u.getEmail(), u.getRol(),
                u.getCalle(), u.getDepto(), u.getRegion(), u.getComuna(), u.getFechaRegistro());
    }
}
