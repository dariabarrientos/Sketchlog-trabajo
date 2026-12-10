package com.sketchlog.dto;

public record AuthResponse(
        String token,
        String tipo,
        String nombre,
        String email
) {
}
