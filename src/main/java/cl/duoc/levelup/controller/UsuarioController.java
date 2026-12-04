package cl.duoc.levelup.controller;

import cl.duoc.levelup.dto.OrdenDtos.OrdenResponse;
import cl.duoc.levelup.dto.UsuarioDtos.UsuarioRequest;
import cl.duoc.levelup.dto.UsuarioDtos.UsuarioResponse;
import cl.duoc.levelup.service.OrdenService;
import cl.duoc.levelup.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "4. Usuarios", description = "CRUD de usuarios del panel. Todos los endpoints: solo Administrador.")
public class UsuarioController {

    private final UsuarioService service;
    private final OrdenService ordenes;

    public UsuarioController(UsuarioService service, OrdenService ordenes) {
        this.service = service;
        this.ordenes = ordenes;
    }

    @GetMapping
    @Operation(summary = "Listar usuarios [Administrador]")
    public List<UsuarioResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{run}")
    @Operation(summary = "Obtener usuario por RUN [Administrador]")
    public UsuarioResponse obtener(@PathVariable String run) {
        return UsuarioResponse.desde(service.buscarPorRun(run));
    }

    @GetMapping("/{run}/ordenes")
    @Operation(summary = "Historial de compras de un usuario [Administrador]")
    public List<OrdenResponse> historial(@PathVariable String run) {
        return ordenes.porCorreo(service.buscarPorRun(run).getCorreo());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear usuario con cualquier rol [Administrador]")
    public UsuarioResponse crear(@Valid @RequestBody UsuarioRequest req) {
        return UsuarioResponse.desde(service.crear(req, null));
    }

    @PutMapping("/{run}")
    @Operation(summary = "Actualizar usuario [Administrador]", description = "Contraseña vacía = se conserva la actual.")
    public UsuarioResponse actualizar(@PathVariable String run, @Valid @RequestBody UsuarioRequest req, Authentication auth) {
        return UsuarioResponse.desde(service.actualizar(run, req, auth.getName()));
    }

    @DeleteMapping("/{run}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar usuario [Administrador]", description = "No permite eliminar la propia cuenta.")
    public void eliminar(@PathVariable String run, Authentication auth) {
        service.eliminar(run, auth.getName());
    }
}
