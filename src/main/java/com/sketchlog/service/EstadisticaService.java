package com.sketchlog.service;

import com.sketchlog.dto.EstadisticaResponse;
import com.sketchlog.entity.EstadoProyecto;
import com.sketchlog.entity.Proyecto;
import com.sketchlog.exception.RecursoNoEncontradoException;
import com.sketchlog.repository.ProyectoRepository;
import com.sketchlog.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class EstadisticaService {

    private final ProyectoRepository proyectoRepository;
    private final UsuarioRepository usuarioRepository;

    public EstadisticaService(ProyectoRepository proyectoRepository, UsuarioRepository usuarioRepository) {
        this.proyectoRepository = proyectoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public EstadisticaResponse calcular(String emailUsuario) {
        Long usuarioId = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"))
                .getId();

        List<Proyecto> proyectos = proyectoRepository.findByUsuarioId(usuarioId);
        long total = proyectos.size();

        // Siempre se devuelven los 3 estados (aunque tengan 0) para que el gráfico quede completo
        Map<String, Long> porEstado = new LinkedHashMap<>();
        for (EstadoProyecto e : EstadoProyecto.values()) {
            porEstado.put(e.name(), 0L);
        }
        proyectos.forEach(p -> porEstado.merge(p.getEstado().name(), 1L, Long::sum));

        Map<String, Long> porCategoria = contarPor(proyectos, Proyecto::getCategoria);
        Map<String, Long> porTecnica = contarPor(proyectos, Proyecto::getTecnica);

        OptionalDouble media = proyectos.stream()
                .filter(p -> p.getCalificacion() != null)
                .mapToInt(Proyecto::getCalificacion)
                .average();
        Double promedio = media.isPresent() ? Math.round(media.getAsDouble() * 100.0) / 100.0 : null;

        double porcentajeTerminados = total == 0 ? 0.0
                : Math.round(porEstado.get(EstadoProyecto.TERMINADO.name()) * 10000.0 / total) / 100.0;

        return new EstadisticaResponse(total, porEstado, porCategoria, porTecnica, promedio, porcentajeTerminados);
    }

    private Map<String, Long> contarPor(List<Proyecto> proyectos, Function<Proyecto, String> campo) {
        return proyectos.stream()
                .collect(Collectors.groupingBy(
                        p -> campo.apply(p).trim(),
                        TreeMap::new,
                        Collectors.counting()));
    }
}
