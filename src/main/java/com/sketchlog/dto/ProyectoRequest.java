package com.sketchlog.dto;

import com.sketchlog.entity.EstadoProyecto;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ProyectoRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120, message = "El nombre no puede pasar de 120 caracteres")
        String nombre,

        @NotBlank(message = "La categoría es obligatoria")
        @Size(max = 60)
        String categoria,

        @NotBlank(message = "La técnica es obligatoria")
        @Size(max = 60)
        String tecnica,

        @NotNull(message = "La fecha es obligatoria (formato AAAA-MM-DD)")
        LocalDate fecha,

        @NotNull(message = "El estado es obligatorio (PENDIENTE, EN_PROGRESO o TERMINADO)")
        EstadoProyecto estado,

        @Min(value = 1, message = "La calificación mínima es 1")
        @Max(value = 5, message = "La calificación máxima es 5")
        Integer calificacion,

        @Size(max = 500, message = "La descripción no puede pasar de 500 caracteres")
        String descripcion
) {
}
