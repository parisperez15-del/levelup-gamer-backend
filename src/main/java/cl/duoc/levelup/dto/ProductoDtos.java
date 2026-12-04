package cl.duoc.levelup.dto;

import cl.duoc.levelup.model.Categoria;
import cl.duoc.levelup.model.Producto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class ProductoDtos {
    private ProductoDtos() {}

    @Schema(description = "Datos para crear o editar un producto")
    public record ProductoRequest(
            @Schema(example = "JM005") @NotBlank @Size(min = 3, max = 20) String codigo,
            @Schema(example = "Monopoly Gamer") @NotBlank @Size(max = 100) String nombre,
            @Schema(example = "Edición especial con personajes de videojuegos") @Size(max = 500) String descripcion,
            @Schema(example = "19990") @NotNull @Min(0) Integer precio,
            @Schema(example = "15990") @Min(0) Integer precioOferta,
            @Schema(example = "10") @NotNull @Min(0) Integer stock,
            @Schema(example = "2") @Min(0) Integer stockCritico,
            @Schema(example = "Juegos de Mesa") @NotBlank String categoria,
            @Schema(example = "/img/juegos-de-mesa.svg") @Size(max = 300) String imagen) {}

    @Schema(description = "Producto de la tienda")
    public record ProductoResponse(
            String codigo, String nombre, String descripcion, Integer precio, Integer precioOferta,
            Integer stock, Integer stockCritico, String categoria, String imagen,
            @Schema(description = "Precio que se cobra (oferta si existe)") Integer precioFinal,
            @Schema(description = "true si stock <= stock crítico") boolean critico) {

        public static ProductoResponse desde(Producto p) {
            return new ProductoResponse(p.getCodigo(), p.getNombre(), p.getDescripcion(), p.getPrecio(),
                    p.getPrecioOferta(), p.getStock(), p.getStockCritico(), p.getCategoria().getNombre(),
                    p.getImagen(), p.precioFinal(), p.esCritico());
        }
    }

    @Schema(description = "Datos para crear o renombrar una categoría")
    public record CategoriaRequest(@Schema(example = "Realidad Virtual") @NotBlank @Size(max = 60) String nombre) {}

    public record CategoriaResponse(Long id, String nombre, long cantidadProductos) {
        public static CategoriaResponse desde(Categoria c, long cantidad) {
            return new CategoriaResponse(c.getId(), c.getNombre(), cantidad);
        }
    }
}
