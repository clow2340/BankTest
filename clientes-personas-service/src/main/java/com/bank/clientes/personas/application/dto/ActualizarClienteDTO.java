package com.bank.clientes.personas.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ActualizarClienteDTO(
        @NotBlank @Size(max = 255)
        @Pattern(regexp = "[^\\p{Cc}\\p{Cs}]*", message = "No se permiten caracteres de control")
        String nombre,
        @NotBlank @Size(max = 255)
        @Pattern(regexp = "[^\\p{Cc}\\p{Cs}]*", message = "No se permiten caracteres de control")
        String genero,
        @NotNull @PositiveOrZero Integer edad,
        @NotBlank @Size(max = 255)
        @Pattern(regexp = "[^\\p{Cc}\\p{Cs}]*", message = "No se permiten caracteres de control")
        String direccion,
        @NotBlank @Size(max = 255)
        @Pattern(regexp = "[^\\p{Cc}\\p{Cs}]*", message = "No se permiten caracteres de control")
        String telefono,
        @NotNull Boolean estado) {
}
