package com.bank.cuentas.movimientos.application.dto;

import com.bank.cuentas.movimientos.domain.model.TipoCuenta;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CrearCuentaDTO(
        @NotBlank @Size(max = 50)
        @Pattern(regexp = "[^\\p{Cc}\\p{Cs}]*", message = "No se permiten caracteres de control")
        String numeroCuenta,
        @NotNull TipoCuenta tipoCuenta,
        @NotNull @PositiveOrZero(message = "El saldo inicial no puede ser negativo")
        @Digits(integer = 17, fraction = 2) BigDecimal saldoInicial,
        @NotNull @Positive Long clienteId) {
}
