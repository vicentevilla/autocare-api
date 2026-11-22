package cl.duoc.autocare.carrito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.autocare.carrito.client.ProductoClient;
import cl.duoc.autocare.carrito.client.ProductoDTO;
import cl.duoc.autocare.carrito.dto.AgregarItemRequest;
import cl.duoc.autocare.carrito.dto.CarritoResponse;
import cl.duoc.autocare.carrito.model.Carrito;
import cl.duoc.autocare.carrito.model.ItemCarrito;
import cl.duoc.autocare.carrito.repository.CarritoRepository;
import cl.duoc.autocare.carrito.service.CarritoService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** ms-productos y MongoDB se simulan con mocks: la prueba corre sin nada encendido. */
@ExtendWith(MockitoExtension.class)
class CarritoServiceTest {
    private static final String EMAIL = "cliente@autocare.cl";
    private static final ProductoDTO ACEITE = new ProductoDTO("p1", "Aceite 10W-40", 30000, 5, "https://img/aceite.png");

    @Mock
    private CarritoRepository repositorio;

    @Mock
    private ProductoClient productoClient;

    @InjectMocks
    private CarritoService servicio;

    @Test
    void agregarProductoNuevoCalculaTotales() {
        when(productoClient.obtener("p1")).thenReturn(ACEITE);
        when(repositorio.findByUsuarioEmail(EMAIL)).thenReturn(Optional.empty());
        when(repositorio.save(any(Carrito.class))).thenAnswer(inv -> inv.getArgument(0));

        CarritoResponse resp = servicio.agregar(EMAIL, new AgregarItemRequest("p1", 2));

        assertEquals(1, resp.items().size());
        assertEquals(2, resp.cantidadTotal());
        assertEquals(60000, resp.total());   // 2 x 30.000
    }

    @Test
    void agregarProductoRepetidoSumaCantidad() {
        Carrito carrito = new Carrito(EMAIL);
        carrito.getItems().add(new ItemCarrito("p1", "Aceite 10W-40", "https://img/aceite.png", 30000, 1));
        when(productoClient.obtener("p1")).thenReturn(ACEITE);
        when(repositorio.findByUsuarioEmail(EMAIL)).thenReturn(Optional.of(carrito));
        when(repositorio.save(any(Carrito.class))).thenAnswer(inv -> inv.getArgument(0));

        CarritoResponse resp = servicio.agregar(EMAIL, new AgregarItemRequest("p1", 2));

        assertEquals(1, resp.items().size());          // no se duplica la línea
        assertEquals(3, resp.items().get(0).cantidad());
    }

    @Test
    void noPermiteSuperarElStock() {
        when(productoClient.obtener("p1")).thenReturn(ACEITE);   // stock 5
        when(repositorio.findByUsuarioEmail(EMAIL)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> servicio.agregar(EMAIL, new AgregarItemRequest("p1", 6)));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(repositorio, never()).save(any());
    }

    @Test
    void quitarProductoQueNoEstaDevuelve404() {
        when(repositorio.findByUsuarioEmail(EMAIL)).thenReturn(Optional.of(new Carrito(EMAIL)));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> servicio.quitar(EMAIL, "no-esta"));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
}
