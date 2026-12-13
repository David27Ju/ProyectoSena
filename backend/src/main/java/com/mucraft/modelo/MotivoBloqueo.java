package com.mucraft.modelo;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidad que representa el catálogo de motivos de bloqueo de usuario (RF-02).
 */
@Entity
@Table(name = "motivos_bloqueo")
public class MotivoBloqueo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_motivo")
    private Integer idMotivo;

    @Column(name = "descripcion_motivo", nullable = false, unique = true)
    private String descripcionMotivo;

    public MotivoBloqueo() {
    }

    public MotivoBloqueo(Integer idMotivo, String descripcionMotivo) {
        this.idMotivo = idMotivo;
        this.descripcionMotivo = descripcionMotivo;
    }

    public Integer getIdMotivo() {
        return idMotivo;
    }

    public void setIdMotivo(Integer idMotivo) {
        this.idMotivo = idMotivo;
    }

    public String getDescripcionMotivo() {
        return descripcionMotivo;
    }

    public void setDescripcionMotivo(String descripcionMotivo) {
        this.descripcionMotivo = descripcionMotivo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MotivoBloqueo that)) return false;
        return Objects.equals(idMotivo, that.idMotivo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idMotivo);
    }
}
