package com.mucraft.modelo;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entidad que representa el catálogo de tipos de documento de identidad (RF-01, RF-25).
 */
@Entity
@Table(name = "tipos_documento")
public class TipoDocumento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo_documento")
    private Integer idTipoDocumento;

    @Column(name = "nombre_tipo_documento", nullable = false, unique = true)
    private String nombreTipoDocumento;

    public TipoDocumento() {
    }

    public TipoDocumento(Integer idTipoDocumento, String nombreTipoDocumento) {
        this.idTipoDocumento = idTipoDocumento;
        this.nombreTipoDocumento = nombreTipoDocumento;
    }

    public Integer getIdTipoDocumento() {
        return idTipoDocumento;
    }

    public void setIdTipoDocumento(Integer idTipoDocumento) {
        this.idTipoDocumento = idTipoDocumento;
    }

    public String getNombreTipoDocumento() {
        return nombreTipoDocumento;
    }

    public void setNombreTipoDocumento(String nombreTipoDocumento) {
        this.nombreTipoDocumento = nombreTipoDocumento;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TipoDocumento that)) return false;
        return Objects.equals(idTipoDocumento, that.idTipoDocumento);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idTipoDocumento);
    }
}
