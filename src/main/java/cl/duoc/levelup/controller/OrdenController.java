package cl.duoc.levelup.controller;

import cl.duoc.levelup.dto.OrdenDtos.OrdenRequest;
import cl.duoc.levelup.dto.OrdenDtos.OrdenResponse;
import cl.duoc.levelup.service.OrdenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ordenes")
@Tag(name = "5. Órdenes", description = "Checkout y boletas")
public class OrdenController {

    private final OrdenService service;

    public OrdenController(OrdenService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear orden (checkout)",
            description = "Público. Si viene JWT, la orden se asocia al usuario. El servidor calcula precios, valida stock y lo descuenta si el pago se aprueba.")
    @ApiResponse(responseCode = "201", description = "Orden registrada (estado Pagada o Rechazada)")
    public OrdenResponse crear(@Valid @RequestBody OrdenRequest req, Authentication auth) {
        return service.crear(req, correo(auth));
    }

    @GetMapping
    @Operation(summary = "Listar todas las órdenes [Administrador, Vendedor]")
    public List<OrdenResponse> listar() {
        return service.listar();
    }

    @GetMapping("/mias")
    @Operation(summary = "Mis compras [cualquier usuario autenticado]")
    public List<OrdenResponse> mias(Authentication auth) {
        return service.porCorreo(auth.getName());
    }

    @GetMapping("/{numero}")
    @Operation(summary = "Detalle de boleta", description = "Administrador y Vendedor ven cualquiera; el Cliente solo las suyas (403 si no).")
    public OrdenResponse obtener(@PathVariable String numero, Authentication auth) {
        boolean personal = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR") || a.getAuthority().equals("ROLE_VENDEDOR"));
        return service.obtener(numero, auth.getName(), personal);
    }

    private String correo(Authentication auth) {
        return (auth == null || auth instanceof AnonymousAuthenticationToken) ? null : auth.getName();
    }
}
