package com.mucraft.modelo.dto;

import java.util.List;

/**
 * DTO de respuesta exitosa al autenticar un usuario en Mucraft (RF-25, RF-06).
 */
public record LoginResponseDTO(
        String token,
        String tokenType,
        long expiresInSeconds,
        UsuarioSesionDTO usuario,
        List<MenuItemDTO> menu
) {
}
