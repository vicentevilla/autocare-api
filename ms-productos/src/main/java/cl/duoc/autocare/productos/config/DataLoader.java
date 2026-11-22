package cl.duoc.autocare.productos.config;

import cl.duoc.autocare.productos.model.Producto;
import cl.duoc.autocare.productos.repository.ProductoRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Si la colección "productos" está vacía, carga el catálogo inicial de AutoCare Pro.
 * Las imágenes son URLs (ya no se usa la carpeta de imágenes del frontend).
 * Para cambiar una imagen: edita el campo "imagen" en Compass o con PUT desde el panel admin.
 */
@Component
public class DataLoader implements CommandLineRunner {
    private final ProductoRepository repositorio;

    public DataLoader(ProductoRepository repositorio) {
        this.repositorio = repositorio;
    }

    /** URL de imagen de relleno. Reemplázala por la foto real del producto. */
    private static String img(String texto) {
        return "https://placehold.co/600x400/1e293b/f8fafc?text=" + texto.replace(" ", "+");
    }

    @Override
    public void run(String... args) {
        if (repositorio.count() > 0) {
            return;
        }
        List<Producto> catalogo = List.of(
                // ---- Aceites ----
                new Producto("Aceite Castrol GTX 20W-50 4L", "Aceite mineral para motores bencineros con alto kilometraje.",
                        "aceites", "Castrol", 28990, 25, img("Castrol GTX 20W-50")),
                new Producto("Aceite Mobil Super 2000 10W-40 4L", "Aceite semisintético para uso diario en ciudad y carretera.",
                        "aceites", "Mobil", 31990, 20, img("Mobil Super 10W-40")),
                new Producto("Aceite Shell Helix HX8 5W-30 4L", "Aceite 100% sintético para motores modernos.",
                        "aceites", "Shell", 42990, 15, img("Shell Helix 5W-30")),
                // ---- Detailing ----
                new Producto("Shampoo Meguiar's Gold Class 473 ml", "Shampoo con acondicionador que limpia sin quitar la cera.",
                        "detailing", "Meguiar's", 12990, 30, img("Shampoo Meguiars")),
                new Producto("Cera Turtle Wax Super Hard Shell", "Cera en pasta de larga duración con alto brillo.",
                        "detailing", "Turtle Wax", 9990, 18, img("Cera Turtle Wax")),
                new Producto("Pack 6 paños de microfibra", "Paños de 40x40 cm para secado y pulido sin rayas.",
                        "detailing", "AutoCare", 7990, 40, img("Microfibras x6")),
                // ---- Ampolletas ----
                new Producto("Ampolleta H4 Philips X-tremeVision", "Hasta 130% más de luz para mayor visibilidad nocturna.",
                        "ampolletas", "Philips", 19990, 22, img("Philips H4")),
                new Producto("Kit LED H7 6000K", "Par de ampolletas LED de luz blanca y bajo consumo.",
                        "ampolletas", "Osram", 24990, 12, img("Kit LED H7")),
                new Producto("Ampolleta T10 LED (par)", "Para luces de posición, patente e interior.",
                        "ampolletas", "AutoCare", 3990, 50, img("T10 LED")),
                // ---- Accesorios ----
                new Producto("Cubre asientos universal (set)", "Set delantero y trasero de tela respirable.",
                        "accesorios", "AutoCare", 34990, 10, img("Cubre asientos")),
                new Producto("Soporte magnético para celular", "Se instala en la rejilla de ventilación.",
                        "accesorios", "Baseus", 8990, 35, img("Soporte celular")),
                new Producto("Alfombras de goma universales (4 piezas)", "Recortables, impermeables y fáciles de lavar.",
                        "accesorios", "AutoCare", 15990, 14, img("Alfombras de goma")));

        repositorio.saveAll(catalogo);
        System.out.println(">> Catálogo inicial cargado: " + catalogo.size() + " productos");
    }
}
