package com.proyecto.esi.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.esi.entity.EstadoPropuesta;
import com.proyecto.esi.entity.Propuesta;

public interface PropuestaRepository extends JpaRepository<Propuesta, Integer> {

    @Override
    @EntityGraph(attributePaths = "categoria")
    Optional<Propuesta> findById(Integer id);

    @Override
    @EntityGraph(attributePaths = "categoria")
    Page<Propuesta> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "categoria")
    Page<Propuesta> findByEstado(EstadoPropuesta estado, Pageable pageable);

    @EntityGraph(attributePaths = "categoria")
    List<Propuesta> findByEstadoAndCategoriaId(EstadoPropuesta estado, Integer categoriaId);

    boolean existsByTitulo(String titulo);
}
