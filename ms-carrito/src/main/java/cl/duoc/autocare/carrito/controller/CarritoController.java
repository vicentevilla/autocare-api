package cl.duoc.autocare.carrito.controller;

import cl.duoc.autocare.carrito.dto.AgregarItemRequest;
import cl.duoc.autocare.carrito.dto.CantidadRequest;
import cl.duoc.autocare.carrito.dto.CarritoResponse;
import cl.duoc.autocare.carrito.service.CarritoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Todas las rutas usan el email del TOKEN (auth.getName()), nunca un id en la URL.
 * Así un usuario no puede ver ni modificar el carrito de otro.
 */
@RestController
@RequestMapping("/api/v1/carrito")
@Tag(name = "Carrito", description = "Carrito del usuario logueado (requiere token)")
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "401", description = "Falta el token o es inválido")
public class CarritoController {
    private final CarritoService servicio;

    public CarritoController(CarritoService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Ver mi carrito", description = "Devuelve items, subtotales, cantidad total y total en CLP.")
    @GetMapping
    public CarritoResponse obtener(Authentication auth) {
        return servicio.obtener(auth.getName());
    }

    @Operation(summary = "Agregar producto", description = "Si ya estaba en el carrito, suma la cantidad.")
    @ApiResponse(responseCode = "400", description = "Stock insuficiente o datos inválidos")
    @ApiResponse(responseCode = "404", description = "El producto no existe")
    @ApiResponse(responseCode = "503", description = "ms-productos no responde")
    @PostMapping("/items")
    public CarritoResponse agregar(@Valid @RequestBody AgregarItemRequest req, Authentication auth) {
        return servicio.agregar(auth.getName(), req);
    }

    @Operation(summary = "Cambiar cantidad de un producto")
    @ApiResponse(responseCode = "400", description = "Stock insuficiente")
    @ApiResponse(responseCode = "404", description = "El producto no está en el carrito")
    @PutMapping("/items/{productoId}")
    public CarritoResponse cambiarCantidad(@PathVariable String productoId,
                                           @Valid @RequestBody CantidadRequest req,
                                           Authentication auth) {
        return servicio.cambiarCantidad(auth.getName(), productoId, req.cantidad());
    }

    @Operation(summary = "Quitar un producto del carrito")
    @ApiResponse(responseCode = "404", description = "El producto no está en el carrito")
    @DeleteMapping("/items/{productoId}")
    public CarritoResponse quitar(@PathVariable String productoId, Authentication auth) {
        return servicio.quitar(auth.getName(), productoId);
    }

    @Operation(summary = "Confirmar compra (checkout)",
            description = "Valida stock, lo descuenta en ms-productos y vacía el carrito. Devuelve lo comprado.")
    @ApiResponse(responseCode = "200", description = "Compra confirmada")
    @ApiResponse(responseCode = "400", description = "Carrito vacío o stock insuficiente")
    @ApiResponse(responseCode = "503", description = "ms-productos no responde")
    @PostMapping("/checkout")
    public CarritoResponse checkout(Authentication auth,
                                    @Parameter(hidden = true) @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return servicio.checkout(auth.getName(), authorization);
    }

        @Operation(summary = "Vaciar el carrito")
    @ApiResponse(responseCode = "204", description = "Carrito vaciado")
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void vaciar(Authentication auth) {
        servicio.vaciar(auth.getName());
    }
}
