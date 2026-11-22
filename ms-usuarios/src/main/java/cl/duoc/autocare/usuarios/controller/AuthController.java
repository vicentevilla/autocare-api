package cl.duoc.autocare.usuarios.controller;

import cl.duoc.autocare.usuarios.dto.AuthResponse;
import cl.duoc.autocare.usuarios.dto.LoginRequest;
import cl.duoc.autocare.usuarios.dto.RegistroRequest;
import cl.duoc.autocare.usuarios.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Registro e inicio de sesión (públicos). Devuelven un token JWT.")
public class AuthController {
    private final AuthService servicio;

    public AuthController(AuthService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Registrar un cliente", description = "Crea una cuenta con rol CLIENTE y devuelve su token JWT.")
    @ApiResponse(responseCode = "201", description = "Cuenta creada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "409", description = "El email ya está registrado")
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registrar(@Valid @RequestBody RegistroRequest req) {
        return servicio.registrar(req);
    }

    @Operation(summary = "Iniciar sesión", description = "Valida email y contraseña. Devuelve el token JWT (dura 2 horas).")
    @ApiResponse(responseCode = "200", description = "Login correcto")
    @ApiResponse(responseCode = "401", description = "Email o contraseña incorrectos")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return servicio.login(req);
    }
}
