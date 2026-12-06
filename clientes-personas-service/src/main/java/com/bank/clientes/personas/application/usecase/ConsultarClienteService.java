package com.bank.clientes.personas.application.usecase;

import com.bank.clientes.personas.domain.model.Cliente;
import com.bank.clientes.personas.domain.port.ClienteRepository;

import java.util.List;
import java.util.Optional;

public class ConsultarClienteService {

    private final ClienteRepository clienteRepository;

    public ConsultarClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public Optional<Cliente> buscarPorId(Long clienteId) {
        return clienteRepository.buscarPorId(clienteId);
    }

    public List<Cliente> buscarTodos() {
        return clienteRepository.buscarTodos();
    }

}
