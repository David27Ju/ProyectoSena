package com.mucraft.modelo.dto;

import java.util.List;

/**
 * DTO agrupado de catálogos para el módulo de usuarios (optimización RNF-01).
 */
public record CatalogosUsuarioDTO(
        List<TipoDocumentoDTO> tiposDocumento,
        List<OpcionCatalogoDTO> generos,
        List<OpcionCatalogoDTO> roles,
        List<OpcionCatalogoDTO> estados,
        List<OpcionCatalogoDTO> motivosBloqueo
) {
    public record OpcionCatalogoDTO(Integer id, String nombre) {
    }
}
