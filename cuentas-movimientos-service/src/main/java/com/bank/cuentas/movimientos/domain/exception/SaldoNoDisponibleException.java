package com.bank.cuentas.movimientos.domain.exception;

public class SaldoNoDisponibleException extends RuntimeException {

    public SaldoNoDisponibleException() {
        super("saldo no disponible");
    }

}
