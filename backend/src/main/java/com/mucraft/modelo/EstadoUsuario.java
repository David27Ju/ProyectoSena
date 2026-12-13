package com.mucraft.modelo;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidad que representa el catálogo de estados operativos del usuario (RF-02).
 */
@Entity
@Table(name = "estado_usuarios")
public class EstadoUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_estado")
    private Integer idEstado;

    @Column(name = "nombre_estado", nullable = false, unique = true)
    private String nombreEstado;

    public EstadoUsuario() {
    }

    public EstadoUsuario(Integer idEstado, String nombreEstado) {
        this.idEstado = idEstado;
        this.nombreEstado = nombreEstado;
    }

    public Integer getIdEstado() {
        return idEstado;
    }

    public void setIdEstado(Integer idEstado) {
        this.idEstado = idEstado;
    }

    public String getNombreEstado() {
        return nombreEstado;
    }

    public void setNombreEstado(String nombreEstado) {
        this.nombreEstado = nombreEstado;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EstadoUsuario that)) return false;
        return Objects.equals(idEstado, that.idEstado);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idEstado);
    }
}
