package cl.duoc.levelup.dto;

import cl.duoc.levelup.model.DetalleOrden;
import cl.duoc.levelup.model.Orden;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.List;

public final class OrdenDtos {
    private OrdenDtos() {}

    public record ItemRequest(
            @Schema(example = "JM001") @NotBlank String codigo,
            @Schema(example = "2") @NotNull @Min(1) Integer cantidad) {}

    public record ClienteDto(
            @Schema(example = "Paris") @NotBlank @Size(max = 50) String nombre,
            @Schema(example = "Pérez") @NotBlank @Size(max = 100) String apellidos,
            @Schema(example = "cliente@gmail.com") @NotBlank @Email String correo) {}

    public record DireccionDto(
            @Schema(example = "Av. Pajaritos 1234") @NotBlank @Size(max = 300) String calle,
            @Schema(example = "603") @Size(max = 50) String departamento,
            @Schema(example = "Región Metropolitana de Santiago") @NotBlank String region,
            @Schema(example = "Maipú") @NotBlank String comuna,
            @Size(max = 300) String indicaciones) {}

    @Schema(description = "Compra enviada desde el checkout. Los precios los calcula el servidor.")
    public record OrdenRequest(
            @NotNull @Valid ClienteDto cliente,
            @NotNull @Valid DireccionDto direccion,
            @NotEmpty @Valid List<ItemRequest> items,
            @Schema(description = "Solo para la demo: fuerza un pago rechazado", example = "false")
            boolean simularRechazo) {}

    public record ItemResponse(String codigo, String nombre, Integer precio, Integer cantidad, Integer subtotal) {
        static ItemResponse desde(DetalleOrden d) {
            return new ItemResponse(d.getCodigoProducto(), d.getNombre(), d.getPrecio(), d.getCantidad(), d.getSubtotal());
        }
    }

    public record OrdenResponse(
            Long id, String numero, LocalDateTime fecha,
            @Schema(example = "Pagada") String estado,
            Integer total, ClienteDto cliente, DireccionDto direccion, List<ItemResponse> items,
            @Schema(description = "Motivo si el pago fue rechazado") String motivo) {

        public static OrdenResponse desde(Orden o) {
            return desde(o, null);
        }

        public static OrdenResponse desde(Orden o, String motivo) {
            return new OrdenResponse(o.getId(), o.getNumero(), o.getFecha(), o.getEstado().getEtiqueta(), o.getTotal(),
                    new ClienteDto(o.getClienteNombre(), o.getClienteApellidos(), o.getClienteCorreo()),
                    new DireccionDto(o.getCalle(), o.getDepartamento(), o.getRegion(), o.getComuna(), o.getIndicaciones()),
                    o.getDetalles().stream().map(ItemResponse::desde).toList(), motivo);
        }
    }
}
