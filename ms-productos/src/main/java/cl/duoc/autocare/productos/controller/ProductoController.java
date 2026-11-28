package cl.duoc.autocare.productos.controller;

import cl.duoc.autocare.productos.dto.ProductoRequest;
import cl.duoc.autocare.productos.dto.StockRequest;
import cl.duoc.autocare.productos.model.Producto;
import cl.duoc.autocare.productos.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "GET es público. POST, PUT y DELETE requieren rol ADMIN.")
public class ProductoController {
    private final ProductoService servicio;

    public ProductoController(ProductoService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Listar productos", description = "Público. Filtra opcionalmente por categoría.")
    @ApiResponse(responseCode = "200", description = "Lista de productos (o [] si no hay)",
            content = @Content(mediaType = "application/json",
                    array = @ArraySchema(schema = @Schema(implementation = Producto.class))))
    @GetMapping
    public List<Producto> listar(
            @Parameter(description = "aceites, detailing, electricidad, accesorios", example = "aceites")
            @RequestParam(required = false) String categoria) {
        return servicio.listar(categoria);
    }

    @Operation(summary = "Listar categorías existentes", description = "Público. Útil para armar el menú del frontend.")
    @GetMapping("/categorias")
    public List<String> categorias() {
        return servicio.categorias();
    }

    @Operation(summary = "Obtener un producto", description = "Público. También lo usa ms-carrito para validar precio y stock.")
    @ApiResponse(responseCode = "404", description = "No existe")
    @GetMapping("/{id}")
    public Producto obtener(@PathVariable String id) {
        return servicio.obtener(id);
    }

    @Operation(summary = "Crear producto (ADMIN)")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "201", description = "Creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos (ej: imagen que no es URL)")
    @ApiResponse(responseCode = "401", description = "Sin token")
    @ApiResponse(responseCode = "403", description = "No es ADMIN")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Producto crear(@Valid @RequestBody ProductoRequest req) {
        return servicio.crear(req);
    }

    @Operation(summary = "Actualizar producto (ADMIN)")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "404", description = "No existe")
    @PutMapping("/{id}")
    public Producto actualizar(@PathVariable String id, @Valid @RequestBody ProductoRequest req) {
        return servicio.actualizar(id, req);
    }

    @Operation(summary = "Descontar stock (usuario logueado)",
            description = "Lo usa ms-carrito al confirmar una compra. Responde 409 si no hay stock suficiente.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Stock actualizado")
    @ApiResponse(responseCode = "409", description = "Stock insuficiente")
    @PutMapping("/{id}/descontar-stock")
    public Producto descontarStock(@PathVariable String id, @Valid @RequestBody StockRequest req) {
        return servicio.descontarStock(id, req.cantidad());
    }

    @Operation(summary = "Eliminar producto (ADMIN)")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "204", description = "Eliminado")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable String id) {
        servicio.eliminar(id);
    }
}
