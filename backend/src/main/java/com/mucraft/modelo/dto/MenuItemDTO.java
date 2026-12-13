package com.mucraft.modelo.dto;

import java.util.List;

/**
 * DTO recursivo que representa la jerarquía de navegación de hasta 3 niveles (RF-05, RF-06).
 */
public record MenuItemDTO(
        String id,
        String titulo,
        String icono,
        String ruta,
        int nivel,
        List<MenuItemDTO> hijos
) {
}
