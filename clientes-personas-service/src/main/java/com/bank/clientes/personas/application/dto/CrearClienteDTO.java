package com.bank.clientes.personas.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;

public record CrearClienteDTO(
                @NotBlank(message = "El nombre es obligatorio") @Size(max = 255)
                @Pattern(regexp = "[^\\p{Cc}\\p{Cs}]*", message = "No se permiten caracteres de control")
                String nombre,

                @NotBlank(message = "El género es obligatorio") @Size(max = 255)
                @Pattern(regexp = "[^\\p{Cc}\\p{Cs}]*", message = "No se permiten caracteres de control")
                String genero,

                @NotNull(message = "La edad es obligatoria") @PositiveOrZero(message = "La edad no puede ser negativa") Integer edad,

                @NotBlank(message = "La identificación es obligatoria") @Size(max = 255)
                @Pattern(regexp = "[^\\p{Cc}\\p{Cs}]*", message = "No se permiten caracteres de control")
                String identificacion,

                @NotBlank(message = "La dirección es obligatoria") @Size(max = 255)
                @Pattern(regexp = "[^\\p{Cc}\\p{Cs}]*", message = "No se permiten caracteres de control")
                String direccion,

                @NotBlank(message = "El teléfono es obligatorio") @Size(max = 255)
                @Pattern(regexp = "[^\\p{Cc}\\p{Cs}]*", message = "No se permiten caracteres de control")
                String telefono,

                @NotBlank(message = "La contraseña es obligatoria")
                @Pattern(regexp = "[^\\p{Cc}\\p{Cs}]*", message = "No se permiten caracteres de control")
                String contrasena) {

    @JsonIgnore
    @AssertTrue(message = "La contraseña debe ocupar como máximo 72 bytes en UTF-8")
    public boolean isContrasenaDentroDelLimite() {
        return contrasena == null || contrasena.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
