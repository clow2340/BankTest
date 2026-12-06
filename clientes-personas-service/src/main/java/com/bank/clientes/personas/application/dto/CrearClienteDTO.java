package com.bank.clientes.personas.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public record CrearClienteDTO(
                @NotBlank(message = "El nombre es obligatorio") String nombre,

                @NotBlank(message = "El género es obligatorio") String genero,

                @PositiveOrZero(message = "La edad no puede ser negativa") int edad,

                @NotBlank(message = "La identificación es obligatoria") String identificacion,

                @NotBlank(message = "La dirección es obligatoria") String direccion,

                @NotBlank(message = "El teléfono es obligatorio") String telefono,

                @NotBlank(message = "La contraseña es obligatoria") String contrasena) {
}
