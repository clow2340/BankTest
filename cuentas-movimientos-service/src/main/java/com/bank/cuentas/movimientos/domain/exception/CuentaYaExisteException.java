package com.bank.cuentas.movimientos.domain.exception;

public class CuentaYaExisteException extends RuntimeException {

    public CuentaYaExisteException(Throwable causa) {
        super("Ya existe una cuenta con ese número", causa);
    }
}
