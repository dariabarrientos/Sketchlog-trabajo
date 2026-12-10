package com.sketchlog.repository;

import com.sketchlog.entity.Proyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface ProyectoRepository extends JpaRepository<Proyecto, Long>, JpaSpecificationExecutor<Proyecto> {

    List<Proyecto> findByUsuarioId(Long usuarioId);

    Optional<Proyecto> findByIdAndUsuarioId(Long id, Long usuarioId);
}
