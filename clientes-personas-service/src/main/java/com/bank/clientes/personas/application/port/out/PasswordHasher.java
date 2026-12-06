package com.bank.clientes.personas.application.port.out;

public interface PasswordHasher {

    String hash(String contrasena);
}
