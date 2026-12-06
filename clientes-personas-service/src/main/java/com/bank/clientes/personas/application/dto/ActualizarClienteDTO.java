package com.bank.clientes.personas.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ActualizarClienteDTO(
        @NotBlank String nombre,
        @NotBlank String genero,
        @NotNull @PositiveOrZero Integer edad,
        @NotBlank String direccion,
        @NotBlank String telefono,
        @NotNull Boolean estado) {
}
