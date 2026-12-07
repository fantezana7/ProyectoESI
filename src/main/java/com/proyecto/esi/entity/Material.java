package com.proyecto.esi.entity;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "material")
public class Material {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_material")
    private Integer id;

    @Column(name = "titulo_material", nullable = false, unique = true, length = 150)
    private String titulo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_material", nullable = false)
    private Categoria categoria;

    @Column(name = "descripcion_material", nullable = false, length = 500)
    private String descripcion;

    @Column(name = "fuente_material", nullable = false, length = 100)
    private String fuente;

    @Column(name = "enlace_material", nullable = false, length = 500)
    private String enlace;

    @Column(name = "tratamiento_material", length = 45)
    private String tratamiento;

    @Column(name = "procedencia_material", length = 45)
    private String procedencia;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "matxpropuesta",
        joinColumns = @JoinColumn(name = "id_material"),
        inverseJoinColumns = @JoinColumn(name = "id_propuesta")
    )
    private Set<Propuesta> propuestas = new HashSet<>();

    public Material() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getFuente() {
        return fuente;
    }

    public void setFuente(String fuente) {
        this.fuente = fuente;
    }

    public String getEnlace() {
        return enlace;
    }

    public void setEnlace(String enlace) {
        this.enlace = enlace;
    }

    public String getTratamiento() {
        return tratamiento;
    }

    public void setTratamiento(String tratamiento) {
        this.tratamiento = tratamiento;
    }

    public String getProcedencia() {
        return procedencia;
    }

    public void setProcedencia(String procedencia) {
        this.procedencia = procedencia;
    }

    public Set<Propuesta> getPropuestas() {
        return propuestas;
    }

    public void setPropuestas(Set<Propuesta> propuestas) {
        this.propuestas = propuestas;
    }
}
