package cl.duoc.autocare.carrito.client;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

/**
 * Comunicación ENTRE MICROSERVICIOS: ms-carrito le habla a ms-productos por HTTP.
 *  - obtener():        GET /api/v1/productos/{id}                   (público)
 *  - descontarStock(): PUT /api/v1/productos/{id}/descontar-stock   (reenvía el token del usuario)
 */
@Component
public class ProductoClient {
    private final RestClient restClient;

    public ProductoClient(@Value("${productos.url}") String productosUrl) {
        this.restClient = RestClient.create(productosUrl);
    }

    public ProductoDTO obtener(String productoId) {
        try {
            ProductoDTO producto = restClient.get()
                    .uri("/api/v1/productos/{id}", productoId)
                    .retrieve()
                    .body(ProductoDTO.class);
            if (producto == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El producto no existe");
            }
            return producto;
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El producto no existe");
        } catch (RestClientException e) {
            throw noDisponible();
        }
    }

    /**
     * Descuenta stock en ms-productos. Se reenvía el header Authorization del usuario
     * porque ese endpoint exige estar logueado.
     */
    public void descontarStock(String productoId, int cantidad, String authorization) {
        try {
            restClient.put()
                    .uri("/api/v1/productos/{id}/descontar-stock", productoId)
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("cantidad", cantidad))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.Conflict e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuficiente para completar la compra");
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Un producto del carrito ya no existe");
        } catch (RestClientException e) {
            throw noDisponible();
        }
    }

    private static ResponseStatusException noDisponible() {
        // ms-productos apagado o con error -> 503 para que el frontend muestre un mensaje claro
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "El servicio de productos no está disponible. Intenta más tarde.");
    }
}
