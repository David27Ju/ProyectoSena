package com.mucraft.modelo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * DTO de entrada para cambiar el rol jerárquico de un usuario (RF-07).
 */
public record CambioRolDTO(
        @NotNull(message = "El rol es obligatorio")
        @Positive(message = "El rol seleccionado no es válido")
        Integer idRol
) {
}
