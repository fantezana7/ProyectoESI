package com.proyecto.esi.controller;

import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.esi.dto.MaterialDetalleResponse;
import com.proyecto.esi.dto.MaterialRequest;
import com.proyecto.esi.dto.MaterialResponse;
import com.proyecto.esi.entity.Material;
import com.proyecto.esi.service.MaterialService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/materiales")
public class MaterialController {

    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @GetMapping
    public ResponseEntity<Page<MaterialResponse>> listar(
            @RequestParam(required = false) Integer categoriaId,
            @ParameterObject @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        Page<Material> materiales = (categoriaId != null)
                ? materialService.listarPorCategoria(categoriaId, pageable)
                : materialService.listarTodos(pageable);

        return ResponseEntity.ok(materiales.map(MaterialResponse::fromEntity));
    }

    @GetMapping("/de-propuestas")
    public ResponseEntity<List<MaterialResponse>> listarDePropuestas() {
        List<MaterialResponse> response = materialService.listarDePropuestas().stream()
                .map(MaterialResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MaterialDetalleResponse> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(
                MaterialDetalleResponse.fromEntity(materialService.buscarPorIdConPropuestas(id)));
    }

    @PostMapping
    public ResponseEntity<MaterialResponse> crear(@Valid @RequestBody MaterialRequest request) {
        Material nuevo = toEntity(request);
        Material guardado = materialService.crear(nuevo, request.categoriaId());
        return ResponseEntity.status(HttpStatus.CREATED).body(MaterialResponse.fromEntity(guardado));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MaterialResponse> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody MaterialRequest request) {
        Material datos = toEntity(request);
        Material actualizado = materialService.actualizar(id, datos, request.categoriaId());
        return ResponseEntity.ok(MaterialResponse.fromEntity(actualizado));
    }

    @PostMapping("/{materialId}/propuestas/{propuestaId}")
    public ResponseEntity<MaterialDetalleResponse> asignarPropuesta(
            @PathVariable Integer materialId,
            @PathVariable Integer propuestaId) {
        Material actualizado = materialService.asignarPropuesta(materialId, propuestaId);
        return ResponseEntity.ok(MaterialDetalleResponse.fromEntity(actualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        materialService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private Material toEntity(MaterialRequest request) {
        Material material = new Material();
        material.setTitulo(request.titulo());
        material.setDescripcion(request.descripcion());
        material.setFuente(request.fuente());
        material.setEnlace(request.enlace());
        material.setTratamiento(request.tratamiento());
        material.setProcedencia(request.procedencia());
        return material;
    }
}
