package com.proyecto.esi.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.esi.entity.EstadoPropuesta;
import com.proyecto.esi.entity.Propuesta;

public interface PropuestaRepository extends JpaRepository<Propuesta, Integer> {

    @Override
    @EntityGraph(attributePaths = "categoria")
    List<Propuesta> findAll();

    @EntityGraph(attributePaths = "categoria")
    List<Propuesta> findByEstado(EstadoPropuesta estado);

    @EntityGraph(attributePaths = "categoria")
    List<Propuesta> findByEstadoAndCategoriaId(EstadoPropuesta estado, Integer categoriaId);

    boolean existsByTitulo(String titulo);
}
