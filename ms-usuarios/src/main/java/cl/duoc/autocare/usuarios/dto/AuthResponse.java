package cl.duoc.autocare.usuarios.dto;

/** Respuesta de login/registro: el token JWT + los datos públicos del usuario. */
public record AuthResponse(String token, UsuarioResponse usuario) {
}
