package cl.duoc.levelup.service;

import cl.duoc.levelup.dto.OrdenDtos.ItemRequest;
import cl.duoc.levelup.dto.OrdenDtos.OrdenRequest;
import cl.duoc.levelup.dto.OrdenDtos.OrdenResponse;
import cl.duoc.levelup.exception.ApiException;
import cl.duoc.levelup.model.*;
import cl.duoc.levelup.repository.OrdenRepository;
import cl.duoc.levelup.repository.ProductoRepository;
import cl.duoc.levelup.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrdenService {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final OrdenRepository ordenes;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;

    public OrdenService(OrdenRepository ordenes, ProductoRepository productos, UsuarioRepository usuarios) {
        this.ordenes = ordenes;
        this.productos = productos;
        this.usuarios = usuarios;
    }

    @Transactional
    public OrdenResponse crear(OrdenRequest req, String correoAutenticado) {
        Map<String, Integer> cantidades = new LinkedHashMap<>();
        for (ItemRequest i : req.items()) cantidades.merge(i.codigo().toUpperCase(), i.cantidad(), Integer::sum);

        Orden orden = new Orden();
        String motivo = null;
        int total = 0;
        for (var entrada : cantidades.entrySet()) {
            Producto p = productos.findById(entrada.getKey())
                    .orElseThrow(() -> ApiException.invalido("El producto " + entrada.getKey() + " ya no existe"));
            int cantidad = entrada.getValue();
            int precio = p.precioFinal();
            DetalleOrden d = new DetalleOrden();
            d.setCodigoProducto(p.getCodigo());
            d.setNombre(p.getNombre());
            d.setPrecio(precio);
            d.setCantidad(cantidad);
            d.setSubtotal(precio * cantidad);
            orden.agregarDetalle(d);
            total += d.getSubtotal();
            if (cantidad > p.getStock() && motivo == null)
                motivo = "Stock insuficiente para " + p.getNombre() + " (disponible: " + p.getStock() + ")";
        }
        if (motivo == null && req.simularRechazo()) motivo = "Pago rechazado por el medio de pago (simulación)";

        boolean aprobada = motivo == null;
        LocalDateTime ahora = LocalDateTime.now();
        orden.setFecha(ahora);
        orden.setNumero(siguienteNumero(ahora));
        orden.setEstado(aprobada ? EstadoOrden.PAGADA : EstadoOrden.RECHAZADA);
        orden.setTotal(total);
        orden.setClienteNombre(req.cliente().nombre().trim());
        orden.setClienteApellidos(req.cliente().apellidos().trim());
        orden.setClienteCorreo(req.cliente().correo().trim().toLowerCase());
        orden.setCalle(req.direccion().calle().trim());
        orden.setDepartamento(req.direccion().departamento());
        orden.setRegion(req.direccion().region());
        orden.setComuna(req.direccion().comuna());
        orden.setIndicaciones(req.direccion().indicaciones());
        if (correoAutenticado != null) usuarios.findByCorreoIgnoreCase(correoAutenticado).ifPresent(orden::setUsuario);

        if (aprobada) {
            for (DetalleOrden d : orden.getDetalles()) {
                Producto p = productos.findById(d.getCodigoProducto()).orElseThrow();
                p.setStock(p.getStock() - d.getCantidad());
            }
        }
        return OrdenResponse.desde(ordenes.save(orden), motivo);
    }

    @Transactional(readOnly = true)
    public List<OrdenResponse> listar() {
        return ordenes.findAllByOrderByFechaDesc().stream().map(OrdenResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public List<OrdenResponse> porCorreo(String correo) {
        return ordenes.findByClienteCorreoIgnoreCaseOrderByFechaDesc(correo).stream().map(OrdenResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public OrdenResponse obtener(String numero, String correo, boolean esPersonal) {
        Orden o = ordenes.findByNumero(numero).orElseThrow(() -> ApiException.noEncontrado("Orden no encontrada"));
        if (!esPersonal && !o.getClienteCorreo().equalsIgnoreCase(correo))
            throw new ApiException(HttpStatus.FORBIDDEN, "Esta orden no te pertenece");
        return OrdenResponse.desde(o);
    }

    private String siguienteNumero(LocalDateTime fecha) {
        String prefijo = fecha.format(FORMATO_FECHA) + "-";
        long correlativo = ordenes.countByNumeroStartingWith(prefijo) + 1;
        String numero;
        do {
            numero = prefijo + String.format("%04d", correlativo++);
        } while (ordenes.findByNumero(numero).isPresent());
        return numero;
    }
}
