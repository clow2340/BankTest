package com.bank.cuentas.movimientos.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Movimiento {

    private final Long id;
    private final String numeroCuenta;
    private final LocalDateTime fecha;
    private final TipoMovimiento tipoMovimiento;
    private final BigDecimal valor;
    private final BigDecimal saldoDisponible;
    private String descripcion;

    public Movimiento(
            Long id,
            String numeroCuenta,
            LocalDateTime fecha,
            TipoMovimiento tipoMovimiento,
            BigDecimal valor,
            BigDecimal saldoDisponible) {
        if (numeroCuenta == null || numeroCuenta.isBlank()) {
            throw new IllegalArgumentException("El número de cuenta es obligatorio");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha es obligatoria");
        }
        if (tipoMovimiento == null) {
            throw new IllegalArgumentException("El tipo de movimiento es obligatorio");
        }
        if (valor == null || valor.signum() == 0) {
            throw new IllegalArgumentException("El valor del movimiento no puede ser cero");
        }
        if (saldoDisponible == null || saldoDisponible.signum() < 0) {
            throw new IllegalArgumentException("El saldo disponible no puede ser negativo");
        }

        boolean depositoInvalido = tipoMovimiento == TipoMovimiento.DEPOSITO && valor.signum() < 0;
        boolean retiroInvalido = tipoMovimiento == TipoMovimiento.RETIRO && valor.signum() > 0;

        if (depositoInvalido || retiroInvalido) {
            throw new IllegalArgumentException(
                    "El signo del valor no coincide con el tipo de movimiento");
        }

        this.id = id;
        this.numeroCuenta = numeroCuenta.trim();
        this.fecha = fecha;
        this.tipoMovimiento = tipoMovimiento;
        this.valor = valor;
        this.saldoDisponible = saldoDisponible;
    }

    public void cambiarDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Long getId() {
        return id;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public TipoMovimiento getTipoMovimiento() {
        return tipoMovimiento;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public BigDecimal getSaldoDisponible() {
        return saldoDisponible;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
