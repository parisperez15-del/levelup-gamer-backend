package cl.duoc.levelup.service;

import cl.duoc.levelup.model.DetalleOrden;
import cl.duoc.levelup.model.EstadoOrden;
import cl.duoc.levelup.model.Orden;
import cl.duoc.levelup.model.Producto;
import cl.duoc.levelup.repository.OrdenRepository;
import cl.duoc.levelup.repository.ProductoRepository;
import cl.duoc.levelup.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ReporteService {

    public record ItemRanking(String nombre, int unidades, int monto) {}

    public record Resumen(int ventasTotales, long ordenesPagadas, long ordenesRechazadas, long totalOrdenes,
                          long totalProductos, long productosCriticos, int unidadesInventario,
                          long inventarioValorizado, long totalUsuarios, List<ItemRanking> masVendidos) {}

    private final OrdenRepository ordenes;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;

    public ReporteService(OrdenRepository ordenes, ProductoRepository productos, UsuarioRepository usuarios) {
        this.ordenes = ordenes;
        this.productos = productos;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public Resumen resumen() {
        List<Orden> todas = ordenes.findAll();
        List<Orden> pagadas = todas.stream().filter(o -> o.getEstado() == EstadoOrden.PAGADA).toList();
        List<Producto> prods = productos.findAll();

        Map<String, int[]> ranking = new HashMap<>();
        for (Orden o : pagadas)
            for (DetalleOrden d : o.getDetalles()) {
                int[] acc = ranking.computeIfAbsent(d.getNombre(), k -> new int[2]);
                acc[0] += d.getCantidad();
                acc[1] += d.getSubtotal();
            }
        List<ItemRanking> masVendidos = ranking.entrySet().stream()
                .map(e -> new ItemRanking(e.getKey(), e.getValue()[0], e.getValue()[1]))
                .sorted(Comparator.comparingInt(ItemRanking::monto).reversed())
                .toList();

        return new Resumen(
                pagadas.stream().mapToInt(Orden::getTotal).sum(),
                pagadas.size(),
                todas.size() - pagadas.size(),
                todas.size(),
                prods.size(),
                prods.stream().filter(Producto::esCritico).count(),
                prods.stream().mapToInt(Producto::getStock).sum(),
                prods.stream().mapToLong(p -> (long) p.getPrecio() * p.getStock()).sum(),
                usuarios.count(),
                masVendidos);
    }
}
