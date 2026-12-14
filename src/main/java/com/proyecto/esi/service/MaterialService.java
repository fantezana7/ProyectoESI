package com.proyecto.esi.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.esi.entity.Categoria;
import com.proyecto.esi.entity.EstadoPropuesta;
import com.proyecto.esi.entity.Material;
import com.proyecto.esi.entity.Propuesta;
import com.proyecto.esi.exception.BusinessRuleException;
import com.proyecto.esi.exception.ResourceNotFoundException;
import com.proyecto.esi.repository.MaterialRepository;

@Service
public class MaterialService {

    private static final int UMBRAL_PRIORITARIO = 3;
    private static final String TRATAMIENTO_PRIORITARIO = "Es Prioritario";

    private final MaterialRepository materialRepository;
    private final CategoriaService categoriaService;
    private final PropuestaService propuestaService;

    public MaterialService(
            MaterialRepository materialRepository,
            CategoriaService categoriaService,
            PropuestaService propuestaService) {
        this.materialRepository = materialRepository;
        this.categoriaService = categoriaService;
        this.propuestaService = propuestaService;
    }

    @Transactional(readOnly = true)
    public Page<Material> listarTodos(Pageable pageable) {
        return materialRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public List<Material> listarDePropuestas() {
        return materialRepository.findByProcedenciaIsNullOrProcedencia(" ");
    }

    @Transactional(readOnly = true)
    public Page<Material> listarPorCategoria(Integer categoriaId, Pageable pageable) {
        categoriaService.buscarPorId(categoriaId);
        return materialRepository.findByCategoriaId(categoriaId, pageable);
    }

    @Transactional(readOnly = true)
    public Material buscarPorId(Integer id) {
        return materialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Material no encontrado con id: " + id));
    }

    @Transactional(readOnly = true)
    public Material buscarPorIdConPropuestas(Integer id) {
        return materialRepository.findByIdWithPropuestas(id)
                .orElseThrow(() -> new ResourceNotFoundException("Material no encontrado con id: " + id));
    }

    @Transactional
    public Material crear(Material material, Integer categoriaId) {
        if (materialRepository.existsByTitulo(material.getTitulo())) {
            throw new BusinessRuleException("Ya existe un material con el título: " + material.getTitulo());
        }
        Categoria categoria = categoriaService.buscarPorId(categoriaId);
        material.setCategoria(categoria);
        return materialRepository.save(material);
    }

    @Transactional
    public Material actualizar(Integer id, Material datos, Integer categoriaId) {
        Material existente = buscarPorId(id);
        if (!existente.getTitulo().equals(datos.getTitulo()) && materialRepository.existsByTitulo(datos.getTitulo())) {
            throw new BusinessRuleException("Ya existe un material con el título: " + datos.getTitulo());
        }
        Categoria categoria = categoriaService.buscarPorId(categoriaId);
        existente.setTitulo(datos.getTitulo());
        existente.setCategoria(categoria);
        existente.setDescripcion(datos.getDescripcion());
        existente.setFuente(datos.getFuente());
        existente.setEnlace(datos.getEnlace());
        existente.setTratamiento(datos.getTratamiento());
        existente.setProcedencia(datos.getProcedencia());
        return materialRepository.save(existente);
    }

    @Transactional
    public void eliminar(Integer id) {
        Material material = buscarPorIdConPropuestas(id);
        material.getPropuestas().clear();
        materialRepository.delete(material);
    }

    @Transactional
    public Material asignarPropuesta(Integer materialId, Integer propuestaId) {
        Material material = buscarPorIdConPropuestas(materialId);
        Propuesta propuesta = propuestaService.buscarPorId(propuestaId);

        if (propuesta.getEstado() != EstadoPropuesta.ACEPTADA) {
            throw new BusinessRuleException("Solo se pueden asignar propuestas en estado ACEPTADA");
        }
        if (!material.getCategoria().getId().equals(propuesta.getCategoria().getId())) {
            throw new BusinessRuleException("La propuesta debe pertenecer a la misma categoría que el material");
        }
        if (material.getPropuestas().contains(propuesta)) {
            throw new BusinessRuleException("La propuesta ya está asignada a este material");
        }

        material.getPropuestas().add(propuesta);
        if (material.getPropuestas().size() > UMBRAL_PRIORITARIO) {
            material.setTratamiento(TRATAMIENTO_PRIORITARIO);
        }

        return materialRepository.save(material);
    }
}
