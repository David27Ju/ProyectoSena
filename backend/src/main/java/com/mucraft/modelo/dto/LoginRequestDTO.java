package com.mucraft.modelo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para la autenticación de usuarios (RF-25).
 */
public record LoginRequestDTO(
        @NotNull(message = "El tipo de documento es obligatorio")
        @Positive(message = "El tipo de documento seleccionado no es válido")
        Integer idTipoDocumento,

        @NotBlank(message = "El número de documento es obligatorio")
        @Size(min = 4, max = 30, message = "El número de documento debe tener entre 4 y 30 caracteres")
        @Pattern(regexp = "^[A-Za-z0-9-]+$", message = "El número de documento contiene caracteres no permitidos")
        String numeroDocumento,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(max = 128, message = "La contraseña excede la longitud permitida")
        String contrasena
) {
}
