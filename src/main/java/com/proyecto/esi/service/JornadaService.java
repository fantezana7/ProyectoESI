package com.proyecto.esi.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.esi.entity.Categoria;
import com.proyecto.esi.entity.Jornada;
import com.proyecto.esi.entity.Material;
import com.proyecto.esi.exception.BusinessRuleException;
import com.proyecto.esi.exception.ResourceNotFoundException;
import com.proyecto.esi.repository.JornadaRepository;

@Service
public class JornadaService {

    private final JornadaRepository jornadaRepository;
    private final CategoriaService categoriaService;
    private final MaterialService materialService;

    public JornadaService(
            JornadaRepository jornadaRepository,
            CategoriaService categoriaService,
            MaterialService materialService) {
        this.jornadaRepository = jornadaRepository;
        this.categoriaService = categoriaService;
        this.materialService = materialService;
    }

    @Transactional(readOnly = true)
    public Page<Jornada> listarTodas(Pageable pageable) {
        return jornadaRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Jornada> listarPorCategoria(Integer categoriaId, Pageable pageable) {
        categoriaService.buscarPorId(categoriaId);
        return jornadaRepository.findByCategoriaId(categoriaId, pageable);
    }

    @Transactional(readOnly = true)
    public Jornada buscarPorId(Integer id) {
        return jornadaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Jornada no encontrada con id: " + id));
    }

    @Transactional(readOnly = true)
    public Jornada buscarPorIdConMateriales(Integer id) {
        return jornadaRepository.findByIdWithMateriales(id)
                .orElseThrow(() -> new ResourceNotFoundException("Jornada no encontrada con id: " + id));
    }

    @Transactional
    public Jornada crear(Jornada jornada, Integer categoriaId) {
        if (jornadaRepository.existsByTitulo(jornada.getTitulo())) {
            throw new BusinessRuleException("Ya existe una jornada con el título: " + jornada.getTitulo());
        }
        Categoria categoria = categoriaService.buscarPorId(categoriaId);
        jornada.setCategoria(categoria);
        return jornadaRepository.save(jornada);
    }

    @Transactional
    public Jornada actualizar(Integer id, Jornada datos, Integer categoriaId) {
        Jornada existente = buscarPorId(id);
        if (!existente.getTitulo().equals(datos.getTitulo()) && jornadaRepository.existsByTitulo(datos.getTitulo())) {
            throw new BusinessRuleException("Ya existe una jornada con el título: " + datos.getTitulo());
        }
        Categoria categoria = categoriaService.buscarPorId(categoriaId);
        existente.setTitulo(datos.getTitulo());
        existente.setReferenteInstitucional(datos.getReferenteInstitucional());
        existente.setObjetivoPedagogico(datos.getObjetivoPedagogico());
        existente.setCategoria(categoria);
        return jornadaRepository.save(existente);
    }

    @Transactional
    public Jornada asignarMaterial(Integer jornadaId, Integer materialId) {
        Jornada jornada = buscarPorIdConMateriales(jornadaId);
        Material material = materialService.buscarPorId(materialId);

        if (!jornada.getCategoria().getId().equals(material.getCategoria().getId())) {
            throw new BusinessRuleException("El material debe pertenecer a la misma categoría que la jornada");
        }
        if (jornada.getMateriales().contains(material)) {
            throw new BusinessRuleException("El material ya está asignado a esta jornada");
        }

        jornada.getMateriales().add(material);
        return jornadaRepository.save(jornada);
    }

    @Transactional
    public void eliminar(Integer id) {
        Jornada jornada = buscarPorIdConMateriales(id);
        jornada.getMateriales().clear();
        jornadaRepository.delete(jornada);
    }
}
