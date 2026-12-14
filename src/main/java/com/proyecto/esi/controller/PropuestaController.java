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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.esi.dto.CambioEstadoRequest;
import com.proyecto.esi.dto.PropuestaRequest;
import com.proyecto.esi.dto.PropuestaResponse;
import com.proyecto.esi.entity.EstadoPropuesta;
import com.proyecto.esi.entity.Propuesta;
import com.proyecto.esi.service.PropuestaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/propuestas")
public class PropuestaController {

    private final PropuestaService propuestaService;

    public PropuestaController(PropuestaService propuestaService) {
        this.propuestaService = propuestaService;
    }

    @GetMapping
    public ResponseEntity<Page<PropuestaResponse>> listar(
            @RequestParam(required = false) EstadoPropuesta estado,
            @ParameterObject @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        Page<Propuesta> propuestas = (estado != null)
                ? propuestaService.listarPorEstado(estado, pageable)
                : propuestaService.listarTodas(pageable);

        return ResponseEntity.ok(propuestas.map(PropuestaResponse::fromEntity));
    }

    @GetMapping("/aceptadas")
    public ResponseEntity<List<PropuestaResponse>> listarAceptadasPorCategoria(
            @RequestParam Integer categoriaId) {
        List<PropuestaResponse> response = propuestaService.listarAceptadasPorCategoria(categoriaId).stream()
                .map(PropuestaResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PropuestaResponse> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(PropuestaResponse.fromEntity(propuestaService.buscarPorId(id)));
    }

    @PostMapping
    public ResponseEntity<PropuestaResponse> crear(@Valid @RequestBody PropuestaRequest request) {
        Propuesta nueva = toEntity(request);
        Propuesta guardada = propuestaService.crear(nueva, request.categoriaId());
        return ResponseEntity.status(HttpStatus.CREATED).body(PropuestaResponse.fromEntity(guardada));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PropuestaResponse> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody PropuestaRequest request) {
        Propuesta datos = toEntity(request);
        Propuesta actualizada = propuestaService.actualizar(id, datos, request.categoriaId());
        return ResponseEntity.ok(PropuestaResponse.fromEntity(actualizada));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<PropuestaResponse> cambiarEstado(
            @PathVariable Integer id,
            @Valid @RequestBody CambioEstadoRequest request) {
        Propuesta actualizada = propuestaService.cambiarEstado(id, request.estado(), request.motivoRechazo());
        return ResponseEntity.ok(PropuestaResponse.fromEntity(actualizada));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        propuestaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private Propuesta toEntity(PropuestaRequest request) {
        Propuesta propuesta = new Propuesta();
        propuesta.setTitulo(request.titulo());
        propuesta.setOrigen(request.origen());
        propuesta.setAutor(request.autor());
        propuesta.setFecha(request.fecha());
        propuesta.setDescripcion(request.descripcion());
        propuesta.setMotivacion(request.motivacion());
        return propuesta;
    }
}
