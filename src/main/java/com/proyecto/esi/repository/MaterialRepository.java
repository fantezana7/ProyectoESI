package com.proyecto.esi.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.esi.entity.Material;

public interface MaterialRepository extends JpaRepository<Material, Integer> {

    @Override
    @EntityGraph(attributePaths = "categoria")
    Page<Material> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "categoria")
    Page<Material> findByCategoriaId(Integer categoriaId, Pageable pageable);

    @EntityGraph(attributePaths = "categoria")
    List<Material> findDistinctByPropuestasIsNotEmpty();

    @Query("""
            SELECT m FROM Material m
            LEFT JOIN FETCH m.categoria
            LEFT JOIN FETCH m.propuestas p
            LEFT JOIN FETCH p.categoria
            WHERE m.id = :id
            """)
    Optional<Material> findByIdWithPropuestas(@Param("id") Integer id);

    boolean existsByTitulo(String titulo);
}
