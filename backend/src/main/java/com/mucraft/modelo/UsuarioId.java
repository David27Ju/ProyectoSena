package com.mucraft.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

/**
 * Llave primaria compuesta para la entidad Usuario: Tipo de documento + Número de documento (RF-01, RF-25).
 */
@Embeddable
public class UsuarioId implements Serializable {

    @Column(name = "id_tipo_documento", nullable = false)
    private Integer idTipoDocumento;

    @Column(name = "numero_documento", nullable = false)
    private String numeroDocumento;

    public UsuarioId() {
    }

    public UsuarioId(Integer idTipoDocumento, String numeroDocumento) {
        this.idTipoDocumento = idTipoDocumento;
        this.numeroDocumento = numeroDocumento;
    }

    public Integer getIdTipoDocumento() {
        return idTipoDocumento;
    }

    public void setIdTipoDocumento(Integer idTipoDocumento) {
        this.idTipoDocumento = idTipoDocumento;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    /**
     * Representación textual usada como identificador de sujeto en Spring Security y JWT.
     */
    public String toSubjectKey() {
        return idTipoDocumento + ":" + numeroDocumento;
    }

    public static UsuarioId fromSubjectKey(String subject) {
        if (subject == null || !subject.contains(":")) {
            throw new IllegalArgumentException("Identificador de sujeto inválido");
        }
        String[] parts = subject.split(":", 2);
        return new UsuarioId(Integer.parseInt(parts[0]), parts[1]);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UsuarioId usuarioId)) return false;
        return Objects.equals(idTipoDocumento, usuarioId.idTipoDocumento)
                && Objects.equals(numeroDocumento, usuarioId.numeroDocumento);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idTipoDocumento, numeroDocumento);
    }
}
