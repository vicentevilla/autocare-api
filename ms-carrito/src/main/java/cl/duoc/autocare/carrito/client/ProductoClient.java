package cl.duoc.autocare.carrito.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

/**
 * Comunicación ENTRE MICROSERVICIOS: ms-carrito le pide a ms-productos los datos de un producto.
 * Hace un GET http://localhost:8082/api/v1/productos/{id} (endpoint público, no necesita token).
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
            // ms-productos apagado o con error -> 503 para que el frontend muestre un mensaje claro
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "El servicio de productos no está disponible. Intenta más tarde.");
        }
    }
}
