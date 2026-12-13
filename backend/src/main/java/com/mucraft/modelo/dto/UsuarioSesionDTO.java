package com.mucraft.modelo.dto;

/**
 * DTO con los datos seguros del usuario autenticado (sin exponer hash ni datos sensibles).
 */
public record UsuarioSesionDTO(
        Integer idTipoDocumento,
        String tipoDocumento,
        String numeroDocumento,
        String nombreCompleto,
        String primerNombre,
        String primerApellido,
        String correo,
        String rol,
        String estado
) {
}
