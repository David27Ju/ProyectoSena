package com.mucraft.modelo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para la modificación de datos editables de un usuario (RF-04).
 * El tipo y número de documento son inmutables.
 */
public record UsuarioUpdateDTO(
        @NotBlank(message = "El primer nombre es obligatorio")
        @Size(max = 60, message = "El primer nombre excede la longitud permitida")
        String primerNombre,

        @Size(max = 60, message = "El segundo nombre excede la longitud permitida")
        String segundoNombre,

        @NotBlank(message = "El primer apellido es obligatorio")
        @Size(max = 60, message = "El primer apellido excede la longitud permitida")
        String primerApellido,

        @Size(max = 60, message = "El segundo apellido excede la longitud permitida")
        String segundoApellido,

        @NotNull(message = "El género es obligatorio")
        @Positive(message = "El género seleccionado no es válido")
        Integer idGenero,

        @NotBlank(message = "El correo electrónico es obligatorio")
        @Email(message = "El formato del correo electrónico no es válido")
        @Size(max = 120, message = "El correo electrónico excede la longitud permitida")
        String correo,

        @NotBlank(message = "El número de teléfono es obligatorio")
        @Pattern(regexp = "^[+\\d\\s()-]{7,20}$", message = "El formato del número de teléfono no es válido")
        String telefono
) {
}
