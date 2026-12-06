package com.bank.cuentas.movimientos.domain.exception;

public class SaldoFueraDeRangoException extends IllegalArgumentException {

    public SaldoFueraDeRangoException() {
        super("El saldo supera el máximo permitido");
    }
}
