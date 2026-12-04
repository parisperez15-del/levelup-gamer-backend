package cl.duoc.levelup.controller;

import cl.duoc.levelup.dto.ProductoDtos.ProductoRequest;
import cl.duoc.levelup.dto.ProductoDtos.ProductoResponse;
import cl.duoc.levelup.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "2. Productos", description = "CRUD de productos. Lectura pública; crear/editar/eliminar solo Administrador.")
public class ProductoController {

    private final ProductoService service;

    public ProductoController(ProductoService service) {
        this.service = service;
    }

    @GetMapping
    @SecurityRequirements
    @Operation(summary = "Listar productos", description = "Opcionalmente filtra por categoría (?categoria=Consolas).")
    public List<ProductoResponse> listar(@Parameter(example = "Consolas") @RequestParam(required = false) String categoria) {
        return service.listar(categoria);
    }

    @GetMapping("/ofertas")
    @SecurityRequirements
    @Operation(summary = "Productos en oferta", description = "Productos con precio de oferta menor al precio normal.")
    public List<ProductoResponse> ofertas() {
        return service.ofertas();
    }

    @GetMapping("/criticos")
    @Operation(summary = "Productos en stock crítico [Administrador, Vendedor]")
    @ApiResponse(responseCode = "403", description = "Rol sin permiso")
    public List<ProductoResponse> criticos() {
        return service.criticos();
    }

    @GetMapping("/{codigo}")
    @SecurityRequirements
    @Operation(summary = "Obtener producto por código")
    @ApiResponse(responseCode = "404", description = "No existe")
    public ProductoResponse obtener(@Parameter(example = "JM001") @PathVariable String codigo) {
        return service.obtener(codigo);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear producto [Administrador]")
    @ApiResponse(responseCode = "201", description = "Creado")
    @ApiResponse(responseCode = "409", description = "Código repetido")
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest req) {
        return service.crear(req);
    }

    @PutMapping("/{codigo}")
    @Operation(summary = "Actualizar producto [Administrador]", description = "El código de la URL manda; no se puede cambiar.")
    public ProductoResponse actualizar(@PathVariable String codigo, @Valid @RequestBody ProductoRequest req) {
        return service.actualizar(codigo, req);
    }

    @DeleteMapping("/{codigo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar producto [Administrador]")
    @ApiResponse(responseCode = "204", description = "Eliminado")
    public void eliminar(@PathVariable String codigo) {
        service.eliminar(codigo);
    }
}
