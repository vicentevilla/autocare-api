package cl.duoc.autocare.productos.exception;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

/**
 * Convierte los errores en un JSON simple y consistente para el frontend:
 *   { "status": 404, "error": "Usuario no encontrado" }
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Errores de negocio lanzados desde los servicios (404, 409, 401...). */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> negocio(ResponseStatusException ex) {
        return respuesta(ex.getStatusCode().value(), ex.getReason(), null);
    }

    /** Falló alguna validación (@NotBlank, @Email, @Size...). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validacion(MethodArgumentNotValidException ex) {
        Map<String, String> campos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(err -> campos.putIfAbsent(err.getField(), err.getDefaultMessage()));
        return respuesta(400, "Datos inválidos", campos);
    }

    /** El cuerpo no es un JSON válido (o un valor no calza, ej: rol "JEFE"). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> jsonInvalido(HttpMessageNotReadableException ex) {
        return respuesta(400, "El cuerpo de la petición no es un JSON válido", null);
    }

    private ResponseEntity<Map<String, Object>> respuesta(int status, String error, Map<String, String> campos) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status);
        body.put("error", error);
        if (campos != null) {
            body.put("campos", campos);
        }
        return ResponseEntity.status(status).body(body);
    }
}
