package cl.duoc.levelup.controller;

import cl.duoc.levelup.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reportes")
@Tag(name = "6. Reportes", description = "Métricas del panel. Solo Administrador.")
public class ReporteController {

    private final ReporteService service;

    public ReporteController(ReporteService service) {
        this.service = service;
    }

    @GetMapping("/resumen")
    @Operation(summary = "Resumen de ventas e inventario [Administrador]")
    public ReporteService.Resumen resumen() {
        return service.resumen();
    }
}
