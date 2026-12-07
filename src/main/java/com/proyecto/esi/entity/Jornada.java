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
@Table(name = "jornada")
public class Jornada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_jornada")
    private Integer id;

    @Column(name = "titulo_jornada", nullable = false, unique = true, length = 100)
    private String titulo;

    @Column(name = "referente_jornada", nullable = false, length = 100)
    private String referenteInstitucional;

    @Column(name = "objetivo_pedagogico", length = 500)
    private String objetivoPedagogico;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria", nullable = false)
    private Categoria categoria;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "jorxmaterial",
        joinColumns = @JoinColumn(name = "id_jornada"),
        inverseJoinColumns = @JoinColumn(name = "id_material")
    )
    private Set<Material> materiales = new HashSet<>();

    public Jornada() {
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

    public String getReferenteInstitucional() {
        return referenteInstitucional;
    }

    public void setReferenteInstitucional(String referenteInstitucional) {
        this.referenteInstitucional = referenteInstitucional;
    }

    public String getObjetivoPedagogico() {
        return objetivoPedagogico;
    }

    public void setObjetivoPedagogico(String objetivoPedagogico) {
        this.objetivoPedagogico = objetivoPedagogico;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Set<Material> getMateriales() {
        return materiales;
    }

    public void setMateriales(Set<Material> materiales) {
        this.materiales = materiales;
    }
}
