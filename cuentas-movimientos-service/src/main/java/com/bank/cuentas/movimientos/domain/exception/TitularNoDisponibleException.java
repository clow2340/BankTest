package com.bank.cuentas.movimientos.domain.exception;

public class TitularNoDisponibleException extends RuntimeException {

    public TitularNoDisponibleException() {
        super("El titular está inactivo o aún no está disponible en Cuentas");
    }
}
