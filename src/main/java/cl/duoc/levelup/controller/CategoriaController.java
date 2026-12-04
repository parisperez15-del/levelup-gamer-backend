package cl.duoc.levelup.controller;

import cl.duoc.levelup.dto.ProductoDtos.CategoriaRequest;
import cl.duoc.levelup.dto.ProductoDtos.CategoriaResponse;
import cl.duoc.levelup.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias")
@Tag(name = "3. Categorías", description = "CRUD de categorías. Lectura pública; escritura solo Administrador.")
public class CategoriaController {

    private final CategoriaService service;

    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    @GetMapping
    @SecurityRequirements
    @Operation(summary = "Listar categorías", description = "Incluye cuántos productos tiene cada una.")
    public List<CategoriaResponse> listar() {
        return service.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear categoría [Administrador]")
    @ApiResponse(responseCode = "409", description = "Ya existe")
    public CategoriaResponse crear(@Valid @RequestBody CategoriaRequest req) {
        return service.crear(req.nombre());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Renombrar categoría [Administrador]")
    public CategoriaResponse renombrar(@PathVariable Long id, @Valid @RequestBody CategoriaRequest req) {
        return service.renombrar(id, req.nombre());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar categoría [Administrador]", description = "Falla con 409 si la categoría aún tiene productos.")
    @ApiResponse(responseCode = "409", description = "Tiene productos asociados")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
