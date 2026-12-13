package com.mucraft.modelo.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Formato estándar para respuestas de error de la API REST de Mucraft.
 */
public record ApiErrorResponse(
        int status,
        String error,
        String message,
        String path,
        LocalDateTime timestamp,
        Map<String, String> fieldErrors
) {
}
