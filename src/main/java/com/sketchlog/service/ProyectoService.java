package com.sketchlog.service;

import com.sketchlog.dto.ProyectoRequest;
import com.sketchlog.dto.ProyectoResponse;
import com.sketchlog.entity.EstadoProyecto;
import com.sketchlog.entity.Proyecto;
import com.sketchlog.entity.Usuario;
import com.sketchlog.exception.RecursoNoEncontradoException;
import com.sketchlog.repository.ProyectoRepository;
import com.sketchlog.repository.UsuarioRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProyectoService {

    private final ProyectoRepository proyectoRepository;
    private final UsuarioRepository usuarioRepository;

    public ProyectoService(ProyectoRepository proyectoRepository, UsuarioRepository usuarioRepository) {
        this.proyectoRepository = proyectoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public ProyectoResponse crear(String emailUsuario, ProyectoRequest request) {
        Usuario usuario = buscarUsuario(emailUsuario);

        Proyecto proyecto = new Proyecto();
        proyecto.setUsuario(usuario);
        copiarDatos(proyecto, request);

        return ProyectoResponse.from(proyectoRepository.save(proyecto));
    }

    @Transactional(readOnly = true)
    public List<ProyectoResponse> listar(String emailUsuario, String categoria, String tecnica,
                                         EstadoProyecto estado, String busqueda) {
        Long usuarioId = buscarUsuario(emailUsuario).getId();

        // Filtros dinámicos: solo se aplican los que vienen con valor
        Specification<Proyecto> spec = (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();
            filtros.add(cb.equal(root.get("usuario").get("id"), usuarioId));

            if (categoria != null && !categoria.isBlank()) {
                filtros.add(cb.equal(cb.lower(root.get("categoria")), categoria.trim().toLowerCase()));
            }
            if (tecnica != null && !tecnica.isBlank()) {
                filtros.add(cb.equal(cb.lower(root.get("tecnica")), tecnica.trim().toLowerCase()));
            }
            if (estado != null) {
                filtros.add(cb.equal(root.get("estado"), estado));
            }
            if (busqueda != null && !busqueda.isBlank()) {
                filtros.add(cb.like(cb.lower(root.get("nombre")), "%" + busqueda.trim().toLowerCase() + "%"));
            }
            return cb.and(filtros.toArray(new Predicate[0]));
        };

        return proyectoRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "fecha"))
                .stream()
                .map(ProyectoResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProyectoResponse obtener(String emailUsuario, Long id) {
        return ProyectoResponse.from(buscarProyecto(emailUsuario, id));
    }

    @Transactional
    public ProyectoResponse actualizar(String emailUsuario, Long id, ProyectoRequest request) {
        Proyecto proyecto = buscarProyecto(emailUsuario, id);
        copiarDatos(proyecto, request);
        return ProyectoResponse.from(proyectoRepository.save(proyecto));
    }

    @Transactional
    public void eliminar(String emailUsuario, Long id) {
        proyectoRepository.delete(buscarProyecto(emailUsuario, id));
    }

    // ---------- Métodos privados ----------

    /** Solo encuentra el proyecto si pertenece al usuario autenticado. */
    private Proyecto buscarProyecto(String emailUsuario, Long id) {
        Long usuarioId = buscarUsuario(emailUsuario).getId();
        return proyectoRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Proyecto no encontrado con id " + id));
    }

    private Usuario buscarUsuario(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    private void copiarDatos(Proyecto proyecto, ProyectoRequest r) {
        proyecto.setNombre(r.nombre().trim());
        proyecto.setCategoria(r.categoria().trim());
        proyecto.setTecnica(r.tecnica().trim());
        proyecto.setFecha(r.fecha());
        proyecto.setEstado(r.estado());
        proyecto.setCalificacion(r.calificacion());
        proyecto.setDescripcion(r.descripcion());
    }
}
