package com.mucraft.modelo;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidad que representa el catálogo de géneros de usuario (RF-01).
 */
@Entity
@Table(name = "generos")
public class Genero {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_genero")
    private Integer idGenero;

    @Column(name = "nombre_genero", nullable = false, unique = true)
    private String nombreGenero;

    public Genero() {
    }

    public Genero(Integer idGenero, String nombreGenero) {
        this.idGenero = idGenero;
        this.nombreGenero = nombreGenero;
    }

    public Integer getIdGenero() {
        return idGenero;
    }

    public void setIdGenero(Integer idGenero) {
        this.idGenero = idGenero;
    }

    public String getNombreGenero() {
        return nombreGenero;
    }

    public void setNombreGenero(String nombreGenero) {
        this.nombreGenero = nombreGenero;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Genero genero)) return false;
        return Objects.equals(idGenero, genero.idGenero);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idGenero);
    }
}
