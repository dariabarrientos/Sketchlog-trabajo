package com.sketchlog.controller;

import com.sketchlog.dto.EstadisticaResponse;
import com.sketchlog.service.EstadisticaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/estadisticas")
@Tag(name = "Estadísticas", description = "Datos para el dashboard y los gráficos de progreso")
public class EstadisticaController {

    private final EstadisticaService estadisticaService;

    public EstadisticaController(EstadisticaService estadisticaService) {
        this.estadisticaService = estadisticaService;
    }

    @Operation(summary = "Estadísticas de los proyectos del usuario (RF08, RF09)")
    @GetMapping
    public EstadisticaResponse obtener(Authentication auth) {
        return estadisticaService.calcular(auth.getName());
    }
}
