package com.bank.clientes.personas.application.port.out;

import com.bank.clientes.personas.domain.model.Cliente;

public interface ClienteEventoOutbox {

    void registrar(Cliente cliente);
}

