package cl.duoc.autocare.usuarios.controller;

import cl.duoc.autocare.usuarios.dto.UsuarioRequest;
import cl.duoc.autocare.usuarios.dto.UsuarioResponse;
import cl.duoc.autocare.usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "Perfil propio (cualquier usuario logueado) y CRUD de usuarios (solo ADMIN)")
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "401", description = "Falta el token o es inválido")
public class UsuarioController {
    private final UsuarioService servicio;

    public UsuarioController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Mi perfil", description = "Datos del usuario dueño del token. Sirve al frontend para restaurar la sesión al recargar.")
    @GetMapping("/me")
    public UsuarioResponse miPerfil(Authentication auth) {
        // auth.getName() es el "subject" del token = email
        return servicio.obtenerPorEmail(auth.getName());
    }

    @Operation(summary = "Listar usuarios (ADMIN)")
    @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN")
    @GetMapping
    public List<UsuarioResponse> listar() {
        return servicio.listar();
    }

    @Operation(summary = "Obtener un usuario por id (ADMIN)")
    @ApiResponse(responseCode = "404", description = "No existe")
    @GetMapping("/{id}")
    public UsuarioResponse obtener(@PathVariable String id) {
        return servicio.obtener(id);
    }

    @Operation(summary = "Crear usuario con rol (ADMIN)")
    @ApiResponse(responseCode = "201", description = "Creado")
    @ApiResponse(responseCode = "409", description = "Email repetido")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse crear(@Valid @RequestBody UsuarioRequest req) {
        return servicio.crear(req);
    }

    @Operation(summary = "Actualizar usuario (ADMIN)", description = "Si password viene vacío, se mantiene la actual.")
    @PutMapping("/{id}")
    public UsuarioResponse actualizar(@PathVariable String id, @Valid @RequestBody UsuarioRequest req) {
        return servicio.actualizar(id, req);
    }

    @Operation(summary = "Eliminar usuario (ADMIN)", description = "Un admin no puede eliminarse a sí mismo.")
    @ApiResponse(responseCode = "204", description = "Eliminado")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable String id, Authentication auth) {
        servicio.eliminar(id, auth.getName());
    }
}
