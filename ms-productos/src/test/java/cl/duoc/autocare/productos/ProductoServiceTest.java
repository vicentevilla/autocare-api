package cl.duoc.autocare.productos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.autocare.productos.dto.ProductoRequest;
import cl.duoc.autocare.productos.model.Producto;
import cl.duoc.autocare.productos.repository.ProductoRepository;
import cl.duoc.autocare.productos.service.ProductoService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {
    private static final String IMG = "https://placehold.co/600x400";

    @Mock
    private ProductoRepository repositorio;

    @InjectMocks
    private ProductoService servicio;

    @Test
    void obtenerInexistenteDevuelve404() {
        when(repositorio.findById("no-existe")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> servicio.obtener("no-existe"));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void crearNormalizaCategoriaAMinusculasYGuardaOferta() {
        when(repositorio.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto p = servicio.crear(new ProductoRequest(" Cera ", "desc", "DETAILING", "Marca",
                9990, 7990, 5, IMG));

        assertEquals("detailing", p.getCategoria());
        assertEquals("Cera", p.getNombre());
        assertEquals(7990, p.getPrecioOferta());
    }

    @Test
    void ofertaMayorOIgualAlPrecioDevuelve400() {
        ProductoRequest req = new ProductoRequest("Cera", null, "detailing", null, 9990, 9990, 5, IMG);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> servicio.crear(req));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(repositorio, never()).save(any());
    }

    @Test
    void listarPorCategoriaIgnoraMayusculas() {
        when(repositorio.findByCategoriaOrderByNombreAsc("aceites")).thenReturn(List.of(new Producto()));

        assertEquals(1, servicio.listar("  ACEITES ").size());
    }

    @Test
    void actualizarInexistenteNoGuarda() {
        when(repositorio.findById("x")).thenReturn(Optional.empty());
        ProductoRequest req = new ProductoRequest("A", null, "aceites", null, 1000, null, 1, IMG);

        assertThrows(ResponseStatusException.class, () -> servicio.actualizar("x", req));
        verify(repositorio, never()).save(any());
    }

    @Test
    void descontarStockRestaUnidades() {
        Producto p = new Producto("Filtro", null, "aceites", null, 6990, null, 10, IMG);
        when(repositorio.findById("p1")).thenReturn(Optional.of(p));
        when(repositorio.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals(7, servicio.descontarStock("p1", 3).getStock());
    }

    @Test
    void descontarMasQueElStockDevuelve409() {
        Producto p = new Producto("Fusibles", null, "electricidad", null, 7990, null, 3, IMG);
        when(repositorio.findById("p2")).thenReturn(Optional.of(p));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> servicio.descontarStock("p2", 4));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(repositorio, never()).save(any());
    }
}
