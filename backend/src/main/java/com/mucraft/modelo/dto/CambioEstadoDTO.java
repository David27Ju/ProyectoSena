package com.mucraft.modelo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * DTO de entrada para cambiar el estado operativo de un usuario (RF-02).
 */
public record CambioEstadoDTO(
        @NotNull(message = "El estado es obligatorio")
        @Positive(message = "El estado seleccionado no es válido")
        Integer idEstado,

        Integer idMotivoBloqueo
) {
}
