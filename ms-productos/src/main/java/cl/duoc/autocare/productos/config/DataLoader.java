package cl.duoc.autocare.productos.config;

import cl.duoc.autocare.productos.model.Producto;
import cl.duoc.autocare.productos.repository.ProductoRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Si la colección "productos" está vacía, carga el catálogo inicial de AutoCare Pro
 * (los mismos 10 productos que tenía el frontend en semilla.js).
 * Las imágenes son URLs: el frontend ya no usa la carpeta public/img.
 * Las URLs son las mismas que se cargaron desde el panel admin (fotos reales).
 * Para cambiar una imagen: panel admin -> Productos -> Editar, o el campo "imagen" en Compass.
 */
@Component
public class DataLoader implements CommandLineRunner {
    private final ProductoRepository repositorio;

    public DataLoader(ProductoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public void run(String... args) {
        if (repositorio.count() > 0) {
            return;
        }
        List<Producto> catalogo = List.of(
                // ---- Aceites & Filtros ----
                new Producto("Aceite sintético 5W-30 (4L)",
                        "Lubricante sintético de alto rendimiento para motores modernos a gasolina. Reduce el desgaste y mantiene el motor limpio.",
                        "aceites", "AutoCare", 15990, 13990, 25,
                        "https://www.tiendacopec.cl/cdn/shop/files/7806358010943.jpg?v=1781114574"),
                new Producto("Filtro de aceite universal",
                        "Compatible con la mayoría de motores 4 cilindros. Cambiar junto al aceite.",
                        "aceites", "AutoCare", 6990, null, 40,
                        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSQkL1wxlMGbZz7i8jq3SfrCk9bsRgijgYDmocNrcEc5hVyrp-kfeh7TII&s=10"),
                // ---- Detailing & Limpieza ----
                new Producto("Shampoo para auto (1L)",
                        "Fórmula de pH neutro que limpia la pintura sin dañar la cera ni el barniz.",
                        "detailing", "AutoCare", 24990, 19990, 12,
                        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTdFdGy3bmV-l73Mt7Eegp0iNEU6vAvOCeTDgUgXspqEDTUIfrOyS4ekro&s=10"),
                new Producto("Cera de protección (250ml)",
                        "Protege la pintura contra rayones, rayos UV y manchas de agua.",
                        "detailing", "AutoCare", 19990, null, 4,
                        "https://media.falabella.com/sodimacCL/85022_01/w=1500,h=1500,fit=cover"),
                new Producto("Agua desmineralizada (1L)",
                        "Ideal para el último enjuague: seca sin dejar marcas de sarro.",
                        "detailing", "AutoCare", 8990, null, 30,
                        "https://cdnx.jumpseller.com/liquifel1/image/77562031/Agua_205L.jpg?1781022172"),
                new Producto("Kit de detailing completo",
                        "Shampoo, cera, paños de microfibra y guante de lavado para dejar tu auto como nuevo.",
                        "detailing", "AutoCare", 39990, 34990, 8,
                        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQrORuYo3O2Ldbbj6jQWv4-Q23ApGjCiKE-WQgkMnzfag&s=10"),
                // ---- Ampolletas & Electricidad ----
                new Producto("Ampolleta LED H4",
                        "Iluminación blanca potente y eficiente. Instalación directa sin modificaciones.",
                        "electricidad", "AutoCare", 12990, 9990, 18,
                        "https://cgmotors.cl/wp-content/uploads/2023/06/h4.jpg"),
                new Producto("Fusible estándar (pack 10)",
                        "Surtido de fusibles de 5 a 30 A para proteger los circuitos de tu auto.",
                        "electricidad", "AutoCare", 7990, null, 3,
                        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRD4GiEAbq4oZSU5nUgiSSLVtxNThJRz0eSjcH87lqoNqUH-kspa0wFqh3h&s=10"),
                // ---- Accesorios ----
                new Producto("Alfombra de goma para auto",
                        "Set de 4 piezas que protege el interior contra barro, agua y suciedad.",
                        "accesorios", "AutoCare", 15990, null, 20,
                        "https://http2.mlstatic.com/D_NQ_NP_728365-MLC77220881339_062024-O.jpg"),
                new Producto("Porta celular magnético",
                        "Se fija a la rejilla de ventilación y sostiene el teléfono con imanes.",
                        "accesorios", "AutoCare", 12990, null, 15,
                        "https://casaroyal.vtexassets.com/arquivos/ids/163545-1200-1200?v=639130024709830000&width=1200&height=1200&aspect=true"));

        repositorio.saveAll(catalogo);
        System.out.println(">> Catálogo inicial cargado: " + catalogo.size() + " productos");
    }
}
