package com.bank.cuentas.movimientos.domain.exception;

public class CuentaInactivaException extends IllegalStateException {

    public CuentaInactivaException() {
        super("La cuenta está inactiva");
    }
}
