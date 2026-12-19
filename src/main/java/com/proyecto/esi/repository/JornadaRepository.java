package com.proyecto.esi.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.esi.entity.Jornada;

public interface JornadaRepository extends JpaRepository<Jornada, Integer> {

    @Override
    @EntityGraph(attributePaths = "categoria")
    Page<Jornada> findAll(Pageable pageable);

    boolean existsByTitulo(String titulo);

    @EntityGraph(attributePaths = "categoria")
    Page<Jornada> findByCategoriaId(Integer categoriaId, Pageable pageable);

    @Query("SELECT j FROM Jornada j LEFT JOIN FETCH j.categoria LEFT JOIN FETCH j.materiales m LEFT JOIN FETCH m.categoria WHERE j.id = :id")
    Optional<Jornada> findByIdWithMateriales(@Param("id") Integer id);
}
