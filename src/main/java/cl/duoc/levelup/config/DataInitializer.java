package cl.duoc.levelup.config;

import cl.duoc.levelup.model.Categoria;
import cl.duoc.levelup.model.Producto;
import cl.duoc.levelup.model.Rol;
import cl.duoc.levelup.model.Usuario;
import cl.duoc.levelup.repository.CategoriaRepository;
import cl.duoc.levelup.repository.ProductoRepository;
import cl.duoc.levelup.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CategoriaRepository categorias;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public DataInitializer(CategoriaRepository categorias, ProductoRepository productos,
                           UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.categorias = categorias;
        this.productos = productos;
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (categorias.count() == 0) cargarCatalogo();
        if (usuarios.count() == 0) cargarUsuarios();
    }

    private void cargarCatalogo() {
        String[][] imagenes = {
                {"Juegos de Mesa", "/img/juegos-de-mesa.svg"}, {"Accesorios", "/img/accesorios.svg"},
                {"Consolas", "/img/consolas.svg"}, {"Computadores Gamers", "/img/computadores-gamers.svg"},
                {"Sillas Gamers", "/img/sillas-gamers.svg"}, {"Mouse", "/img/mouse.svg"},
                {"Mousepad", "/img/mousepad.svg"}, {"Poleras Personalizadas", "/img/poleras-personalizadas.svg"},
                {"Polerones Gamers Personalizados", "/img/polerones-gamers-personalizados.svg"},
                {"Servicio Técnico", "/img/servicio-tecnico.svg"}};
        Map<String, Categoria> cats = new LinkedHashMap<>();
        for (String[] c : imagenes) cats.put(c[0], categorias.save(new Categoria(c[0])));

        p("JM001", "Juegos de Mesa", "Catan", 29990, 24990, 18, 4, "Clásico juego de estrategia donde los jugadores compiten por colonizar la isla de Catan. Ideal para 3-4 jugadores.", cats);
        p("JM002", "Juegos de Mesa", "Carcassonne", 24990, null, 12, 3, "Juego de colocación de fichas alrededor de la fortaleza medieval de Carcassonne. Para 2-5 jugadores.", cats);
        p("JM003", "Juegos de Mesa", "Dixit", 27990, null, 3, 4, "Juego de cartas ilustradas y narración. Para 3-6 jugadores.", cats);
        p("JM004", "Juegos de Mesa", "Ticket to Ride", 32990, null, 10, 3, "Conecta ciudades construyendo rutas de tren por el mapa. Para 2-5 jugadores.", cats);
        p("AC001", "Accesorios", "Controlador Inalámbrico Xbox Series X", 59990, 49990, 25, 5, "Botones mapeables y respuesta táctil mejorada. Compatible con Xbox y PC.", cats);
        p("AC002", "Accesorios", "Auriculares Gamer HyperX Cloud II", 79990, null, 14, 3, "Sonido envolvente, micrófono desmontable y almohadillas viscoelásticas.", cats);
        p("CO001", "Consolas", "PlayStation 5", 549990, 499990, 2, 2, "Consola de última generación de Sony: gráficos impresionantes y carga ultrarrápida.", cats);
        p("CG001", "Computadores Gamers", "PC Gamer ASUS ROG Strix", 1299990, null, 4, 1, "Equipo potente con los últimos componentes para un rendimiento excepcional.", cats);
        p("SG001", "Sillas Gamers", "Silla Gamer Secretlab Titan", 349990, 299990, 9, 2, "Soporte ergonómico y ajustes personalizables para sesiones largas.", cats);
        p("MS001", "Mouse", "Mouse Gamer Logitech G502 HERO", 49990, null, 30, 6, "Sensor de alta precisión y botones personalizables.", cats);
        p("MP001", "Mousepad", "Mousepad Razer Goliathus Extended Chroma", 29990, null, 20, 4, "Área amplia con iluminación RGB y superficie uniforme.", cats);
        p("PP001", "Poleras Personalizadas", "Polera Gamer Personalizada 'Level-Up'", 14990, null, 40, 8, "Camiseta cómoda, personalizable con tu gamer tag.", cats);
        p("PG001", "Polerones Gamers Personalizados", "Polerón Gamer Personalizado 'Level-Up'", 24990, null, 22, 5, "Polerón abrigado y personalizable para maratones de juego.", cats);
        p("ST001", "Servicio Técnico", "Diagnóstico y Mantención de PC Gamer", 19990, null, 50, 0, "Revisión, limpieza y optimización de tu equipo por técnicos Level-Up.", cats);
        log.info("Catálogo inicial cargado: {} categorías, {} productos", categorias.count(), productos.count());
    }

    private void p(String codigo, String cat, String nombre, int precio, Integer oferta, int stock, int critico,
                   String desc, Map<String, Categoria> cats) {
        Producto x = new Producto();
        x.setCodigo(codigo);
        x.setCategoria(cats.get(cat));
        x.setNombre(nombre);
        x.setPrecio(precio);
        x.setPrecioOferta(oferta);
        x.setStock(stock);
        x.setStockCritico(critico);
        x.setDescripcion(desc);
        productos.save(x);
    }

    private void cargarUsuarios() {
        u("123456785", "Administradora", "Level-Up", "admin@duoc.cl", "admin123", Rol.ADMINISTRADOR,
                "Región Metropolitana de Santiago", "Maipú", "Av. Principal 123");
        u("987654325", "Vendedor", "Demo", "vendedor@gmail.com", "vend123", Rol.VENDEDOR,
                "Región de Ñuble", "Chillán", "Calle Comercio 456");
        u("19011029K","Cliente", "Demo", "cliente@gmail.com", "cli123", Rol.CLIENTE,
                "Región Metropolitana de Santiago", "Cerrillos", "Pasaje Los Aromos 77");
        log.info("Usuarios demo creados: admin@duoc.cl / vendedor@gmail.com / cliente@gmail.com");
    }

    private void u(String run, String nombre, String apellidos, String correo, String clave, Rol rol,
                   String region, String comuna, String direccion) {
        Usuario x = new Usuario();
        x.setRun(run);
        x.setNombre(nombre);
        x.setApellidos(apellidos);
        x.setCorreo(correo);
        x.setContrasena(encoder.encode(clave));
        x.setRol(rol);
        x.setRegion(region);
        x.setComuna(comuna);
        x.setDireccion(direccion);
        usuarios.save(x);
    }
}
