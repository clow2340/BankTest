package com.bank.clientes.personas.domain.port;

import com.bank.clientes.personas.domain.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository {

    Cliente guardar(Cliente cliente);

    Optional<Cliente> buscarPorId(Long clienteId);

    Optional<Cliente> buscarPorIdentificacion(String identificacion);

    List<Cliente> buscarTodos();

    void eliminarPorId(Long clienteId);

    boolean desactivarPorId(Long clienteId);

    Optional<Cliente> buscarPorIdParaActualizar(Long clienteId);
}
