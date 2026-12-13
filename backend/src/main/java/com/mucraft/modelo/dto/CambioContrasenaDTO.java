package com.mucraft.modelo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * DTO de entrada para que el usuario autenticado cambie su propia contraseña (RF-26, RNF-05).
 */
public record CambioContrasenaDTO(
        @NotBlank(message = "La contraseña actual es obligatoria")
        String contrasenaActual,

        @NotBlank(message = "La nueva contraseña es obligatoria")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,128}$",
                message = "La nueva contraseña debe tener mínimo 8 caracteres, mayúscula, minúscula, número y carácter especial"
        )
        String nuevaContrasena,

        @NotBlank(message = "Debe confirmar la nueva contraseña")
        String confirmarNuevaContrasena
) {
}
