package com.proyecto.esi.controller;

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

import com.proyecto.esi.dto.JornadaDetalleResponse;
import com.proyecto.esi.dto.JornadaRequest;
import com.proyecto.esi.dto.JornadaResponse;
import com.proyecto.esi.entity.Jornada;
import com.proyecto.esi.service.JornadaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/jornadas")
public class JornadaController {

    private final JornadaService jornadaService;

    public JornadaController(JornadaService jornadaService) {
        this.jornadaService = jornadaService;
    }

    @GetMapping
    public ResponseEntity<Page<JornadaResponse>> listar(
            @RequestParam(required = false) Integer categoriaId,
            @ParameterObject @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        Page<Jornada> jornadas = (categoriaId != null)
                ? jornadaService.listarPorCategoria(categoriaId, pageable)
                : jornadaService.listarTodas(pageable);

        return ResponseEntity.ok(jornadas.map(JornadaResponse::fromEntity));
    }

    @GetMapping("/{id}")
    public ResponseEntity<JornadaDetalleResponse> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(
                JornadaDetalleResponse.fromEntity(jornadaService.buscarPorIdConMateriales(id)));
    }

    @PostMapping
    public ResponseEntity<JornadaResponse> crear(@Valid @RequestBody JornadaRequest request) {
        Jornada nueva = toEntity(request);
        Jornada guardada = jornadaService.crear(nueva, request.categoriaId());
        return ResponseEntity.status(HttpStatus.CREATED).body(JornadaResponse.fromEntity(guardada));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JornadaResponse> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody JornadaRequest request) {
        Jornada datos = toEntity(request);
        Jornada actualizada = jornadaService.actualizar(id, datos, request.categoriaId());
        return ResponseEntity.ok(JornadaResponse.fromEntity(actualizada));
    }

    @PostMapping("/{jornadaId}/materiales/{materialId}")
    public ResponseEntity<JornadaDetalleResponse> asignarMaterial(
            @PathVariable Integer jornadaId,
            @PathVariable Integer materialId) {
        Jornada actualizada = jornadaService.asignarMaterial(jornadaId, materialId);
        return ResponseEntity.ok(JornadaDetalleResponse.fromEntity(actualizada));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        jornadaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private Jornada toEntity(JornadaRequest request) {
        Jornada jornada = new Jornada();
        jornada.setTitulo(request.titulo());
        jornada.setReferenteInstitucional(request.referenteInstitucional());
        jornada.setObjetivoPedagogico(request.objetivoPedagogico());
        return jornada;
    }
}
