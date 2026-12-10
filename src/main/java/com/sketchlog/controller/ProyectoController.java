package com.sketchlog.controller;

import com.sketchlog.dto.ProyectoRequest;
import com.sketchlog.dto.ProyectoResponse;
import com.sketchlog.entity.EstadoProyecto;
import com.sketchlog.service.ProyectoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proyectos")
@Tag(name = "Proyectos", description = "CRUD de proyectos de dibujo del usuario autenticado")
public class ProyectoController {

    private final ProyectoService proyectoService;

    public ProyectoController(ProyectoService proyectoService) {
        this.proyectoService = proyectoService;
    }

    @Operation(summary = "Registrar un nuevo proyecto (RF01, RF05, RF06)")
    @PostMapping
    public ResponseEntity<ProyectoResponse> crear(@Valid @RequestBody ProyectoRequest request,
                                                  Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(proyectoService.crear(auth.getName(), request));
    }

    @Operation(summary = "Listar proyectos, con filtros opcionales (RF02, RF07)")
    @GetMapping
    public List<ProyectoResponse> listar(@RequestParam(required = false) String categoria,
                                         @RequestParam(required = false) String tecnica,
                                         @RequestParam(required = false) EstadoProyecto estado,
                                         @RequestParam(required = false) String busqueda,
                                         Authentication auth) {
        return proyectoService.listar(auth.getName(), categoria, tecnica, estado, busqueda);
    }

    @Operation(summary = "Ver el detalle de un proyecto (RF02)")
    @GetMapping("/{id}")
    public ProyectoResponse obtener(@PathVariable Long id, Authentication auth) {
        return proyectoService.obtener(auth.getName(), id);
    }

    @Operation(summary = "Editar un proyecto, incluido su estado (RF03, RF06)")
    @PutMapping("/{id}")
    public ProyectoResponse actualizar(@PathVariable Long id,
                                       @Valid @RequestBody ProyectoRequest request,
                                       Authentication auth) {
        return proyectoService.actualizar(auth.getName(), id, request);
    }

    @Operation(summary = "Eliminar un proyecto (RF04)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, Authentication auth) {
        proyectoService.eliminar(auth.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
