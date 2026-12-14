package com.proyecto.esi.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.esi.entity.Categoria;
import com.proyecto.esi.entity.EstadoPropuesta;
import com.proyecto.esi.entity.Propuesta;
import com.proyecto.esi.exception.BusinessRuleException;
import com.proyecto.esi.exception.ResourceNotFoundException;
import com.proyecto.esi.repository.PropuestaRepository;

@Service
public class PropuestaService {

    private final PropuestaRepository propuestaRepository;
    private final CategoriaService categoriaService;

    public PropuestaService(PropuestaRepository propuestaRepository, CategoriaService categoriaService) {
        this.propuestaRepository = propuestaRepository;
        this.categoriaService = categoriaService;
    }

    @Transactional(readOnly = true)
    public Page<Propuesta> listarTodas(Pageable pageable) {
        return propuestaRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Propuesta> listarPorEstado(EstadoPropuesta estado, Pageable pageable) {
        return propuestaRepository.findByEstado(estado, pageable);
    }

    @Transactional(readOnly = true)
    public List<Propuesta> listarAceptadasPorCategoria(Integer categoriaId) {
        categoriaService.buscarPorId(categoriaId);
        return propuestaRepository.findByEstadoAndCategoriaId(EstadoPropuesta.ACEPTADA, categoriaId);
    }

    @Transactional(readOnly = true)
    public Propuesta buscarPorId(Integer id) {
        return propuestaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Propuesta no encontrada con id: " + id));
    }

    @Transactional
    public Propuesta crear(Propuesta propuesta, Integer categoriaId) {
        if (propuestaRepository.existsByTitulo(propuesta.getTitulo())) {
            throw new BusinessRuleException("Ya existe una propuesta con el título: " + propuesta.getTitulo());
        }
        Categoria categoria = categoriaService.buscarPorId(categoriaId);
        propuesta.setCategoria(categoria);
        propuesta.setEstado(EstadoPropuesta.PENDIENTE);
        propuesta.setMotivoRechazo(null);
        return propuestaRepository.save(propuesta);
    }

    @Transactional
    public Propuesta actualizar(Integer id, Propuesta datos, Integer categoriaId) {
        Propuesta existente = buscarPorId(id);
        if (!existente.getTitulo().equals(datos.getTitulo()) && propuestaRepository.existsByTitulo(datos.getTitulo())) {
            throw new BusinessRuleException("Ya existe una propuesta con el título: " + datos.getTitulo());
        }
        Categoria categoria = categoriaService.buscarPorId(categoriaId);
        existente.setTitulo(datos.getTitulo());
        existente.setOrigen(datos.getOrigen());
        existente.setCategoria(categoria);
        existente.setAutor(datos.getAutor());
        existente.setFecha(datos.getFecha());
        existente.setDescripcion(datos.getDescripcion());
        existente.setMotivacion(datos.getMotivacion());
        return propuestaRepository.save(existente);
    }

    @Transactional
    public Propuesta cambiarEstado(Integer id, EstadoPropuesta nuevoEstado, String motivoRechazo) {
        Propuesta propuesta = buscarPorId(id);
        if (nuevoEstado == EstadoPropuesta.RECHAZADA && (motivoRechazo == null || motivoRechazo.isBlank())) {
            throw new BusinessRuleException("Debe indicar un motivo de rechazo al rechazar una propuesta");
        }
        propuesta.setEstado(nuevoEstado);
        propuesta.setMotivoRechazo(nuevoEstado == EstadoPropuesta.RECHAZADA ? motivoRechazo : null);
        return propuestaRepository.save(propuesta);
    }

    @Transactional
    public void eliminar(Integer id) {
        Propuesta propuesta = buscarPorId(id);
        propuestaRepository.delete(propuesta);
    }
}
