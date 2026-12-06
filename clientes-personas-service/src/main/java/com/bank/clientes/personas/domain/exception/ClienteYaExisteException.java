package com.bank.clientes.personas.domain.exception;

public class ClienteYaExisteException extends RuntimeException {

    public ClienteYaExisteException(String identificacion) {
        super("Ya existe un cliente con identificación " + identificacion);
    }
}
