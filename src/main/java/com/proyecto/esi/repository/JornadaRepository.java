package com.proyecto.esi.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.esi.entity.Jornada;

public interface JornadaRepository extends JpaRepository<Jornada, Integer> {

    boolean existsByTitulo(String titulo);

    List<Jornada> findByCategoriaId(Integer categoriaId);

    @Query("SELECT j FROM Jornada j LEFT JOIN FETCH j.materiales WHERE j.id = :id")
    Optional<Jornada> findByIdWithMateriales(@Param("id") Integer id);
}
