package com.bank.cuentas.movimientos.domain.model;

import com.bank.cuentas.movimientos.domain.exception.CuentaInactivaException;
import com.bank.cuentas.movimientos.domain.exception.SaldoNoDisponibleException;

import java.math.BigDecimal;

public class Cuenta {

    private final String numeroCuenta;
    private final TipoCuenta tipoCuenta;
    private final BigDecimal saldoInicial;
    private final Long clienteId;
    private boolean estado;
    private BigDecimal saldoDisponible;

    public Cuenta(
            String numeroCuenta,
            TipoCuenta tipoCuenta,
            BigDecimal saldoInicial,
            boolean estado,
            Long clienteId) {
        this(numeroCuenta, tipoCuenta, saldoInicial, estado, clienteId, saldoInicial);
    }

    private Cuenta(
            String numeroCuenta,
            TipoCuenta tipoCuenta,
            BigDecimal saldoInicial,
            boolean estado,
            Long clienteId,
            BigDecimal saldoDisponible) {
        if (numeroCuenta == null || numeroCuenta.isBlank()) {
            throw new IllegalArgumentException("El número de cuenta es obligatorio");
        }
        if (tipoCuenta == null) {
            throw new IllegalArgumentException("El tipo de cuenta es obligatorio");
        }
        if (saldoInicial == null || saldoInicial.signum() < 0) {
            throw new IllegalArgumentException("El saldo inicial debe ser mayor o igual a cero");
        }
        if (saldoDisponible == null || saldoDisponible.signum() < 0) {
            throw new IllegalArgumentException("El saldo disponible debe ser mayor o igual a cero");
        }
        if (clienteId == null) {
            throw new IllegalArgumentException("El cliente es obligatorio");
        }

        this.numeroCuenta = numeroCuenta.trim();
        this.tipoCuenta = tipoCuenta;
        this.saldoInicial = saldoInicial;
        this.saldoDisponible = saldoDisponible;
        this.estado = estado;
        this.clienteId = clienteId;
    }

    public void aplicarMovimiento(BigDecimal valor) {
        if (!estado) {
            throw new CuentaInactivaException();
        }
        if (valor == null || valor.signum() == 0) {
            throw new IllegalArgumentException("El valor del movimiento no puede ser cero");
        }

        BigDecimal nuevoSaldo = saldoDisponible.add(valor);

        if (nuevoSaldo.signum() < 0) {
            throw new SaldoNoDisponibleException();
        }

        saldoDisponible = nuevoSaldo;
    }

    public static Cuenta restaurar(
            String numeroCuenta,
            TipoCuenta tipoCuenta,
            BigDecimal saldoInicial,
            boolean estado,
            Long clienteId,
            BigDecimal saldoDisponible) {
        return new Cuenta(
                numeroCuenta, tipoCuenta, saldoInicial, estado, clienteId, saldoDisponible);
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public TipoCuenta getTipoCuenta() {
        return tipoCuenta;
    }

    public BigDecimal getSaldoInicial() {
        return saldoInicial;
    }

    public BigDecimal getSaldoDisponible() {
        return saldoDisponible;
    }

    public boolean isEstado() {
        return estado;
    }

    public Long getClienteId() {
        return clienteId;
    }
}
