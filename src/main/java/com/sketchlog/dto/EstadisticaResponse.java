package com.sketchlog.dto;

import java.util.Map;

public record EstadisticaResponse(
        long totalProyectos,
        Map<String, Long> porEstado,
        Map<String, Long> porCategoria,
        Map<String, Long> porTecnica,
        Double calificacionPromedio,
        double porcentajeTerminados
) {
}
