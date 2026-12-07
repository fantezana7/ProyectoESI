package com.proyecto.esi.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.esi.dto.CategoriaRequest;
import com.proyecto.esi.dto.CategoriaResponse;
import com.proyecto.esi.entity.Categoria;
import com.proyecto.esi.service.CategoriaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public ResponseEntity<List<CategoriaResponse>> listarTodas() {
        List<CategoriaResponse> response = categoriaService.listarTodas().stream()
                .map(CategoriaResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaResponse> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(CategoriaResponse.fromEntity(categoriaService.buscarPorId(id)));
    }

    @PostMapping
    public ResponseEntity<CategoriaResponse> crear(@Valid @RequestBody CategoriaRequest request) {
        Categoria nueva = new Categoria(request.nombre(), request.descripcion());
        Categoria guardada = categoriaService.crear(nueva);
        return ResponseEntity.status(HttpStatus.CREATED).body(CategoriaResponse.fromEntity(guardada));
    }
}
