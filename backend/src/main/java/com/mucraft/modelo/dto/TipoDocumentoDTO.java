package com.mucraft.modelo.dto;

/**
 * DTO de salida para el catálogo de tipos de documento.
 */
public record TipoDocumentoDTO(
        Integer idTipoDocumento,
        String nombreTipoDocumento
) {
}
