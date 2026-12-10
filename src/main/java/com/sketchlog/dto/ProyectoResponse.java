package com.sketchlog.dto;

import com.sketchlog.entity.EstadoProyecto;
import com.sketchlog.entity.Proyecto;

import java.time.LocalDate;

public record ProyectoResponse(
        Long id,
        String nombre,
        String categoria,
        String tecnica,
        LocalDate fecha,
        EstadoProyecto estado,
        Integer calificacion,
        String descripcion
) {
    public static ProyectoResponse from(Proyecto p) {
        return new ProyectoResponse(
                p.getId(),
                p.getNombre(),
                p.getCategoria(),
                p.getTecnica(),
                p.getFecha(),
                p.getEstado(),
                p.getCalificacion(),
                p.getDescripcion()
        );
    }
}
