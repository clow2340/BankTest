package com.bank.cuentas.movimientos.domain.model;

import com.bank.cuentas.movimientos.domain.exception.SaldoNoDisponibleException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CuentaTest {

    @Test
    void debeAumentarElSaldoConUnDeposito() {
        Cuenta cuenta = crearCuenta("2000.00");

        cuenta.aplicarMovimiento(new BigDecimal("600.00"));

        assertEquals(new BigDecimal("2600.00"), cuenta.getSaldoDisponible());
    }

    @Test
    void debeDisminuirElSaldoConUnRetiro() {
        Cuenta cuenta = crearCuenta("2000.00");

        cuenta.aplicarMovimiento(new BigDecimal("-500.00"));

        assertEquals(new BigDecimal("1500.00"), cuenta.getSaldoDisponible());
    }

    @Test
    void debeRechazarUnRetiroQueSupereElSaldoDisponible() {
        Cuenta cuenta = crearCuenta("100.00");

        SaldoNoDisponibleException exception = assertThrows(
                SaldoNoDisponibleException.class,
                () -> cuenta.aplicarMovimiento(new BigDecimal("-150.00")));

        assertEquals("saldo no disponible", exception.getMessage());
        assertEquals(new BigDecimal("100.00"), cuenta.getSaldoDisponible());
    }

    private Cuenta crearCuenta(String saldoInicial) {

        return new Cuenta(
                "478758",
                TipoCuenta.AHORROS,
                new BigDecimal(saldoInicial),
                true,
                1L);
    }
}
