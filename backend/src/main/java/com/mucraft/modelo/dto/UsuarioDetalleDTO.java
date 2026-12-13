package com.mucraft.modelo.dto;

/**
 * DTO de salida con la vista completa o tabular del usuario (RF-01, RF-03, RF-04).
 */
public record UsuarioDetalleDTO(
        Integer idTipoDocumento,
        String tipoDocumento,
        String numeroDocumento,
        String primerNombre,
        String segundoNombre,
        String primerApellido,
        String segundoApellido,
        String nombreCompleto,
        Integer idGenero,
        String genero,
        String correo,
        String telefono,
        Integer idRol,
        String rol,
        Integer idEstado,
        String estado,
        Integer idMotivoBloqueo,
        String motivoBloqueo
) {
}
