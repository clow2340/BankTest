package com.bank.clientes.personas.application.usecase;

import com.bank.clientes.personas.application.dto.ActualizarClienteDTO;
import com.bank.clientes.personas.application.port.out.ClienteEventoOutbox;
import com.bank.clientes.personas.domain.model.Cliente;
import com.bank.clientes.personas.domain.port.ClienteRepository;

import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

public class ActualizarClienteService {

    private final ClienteRepository clienteRepository;

    private final ClienteEventoOutbox clienteEventoOutbox;

    public ActualizarClienteService(
            ClienteRepository clienteRepository,
            ClienteEventoOutbox clienteEventoOutbox) {
        this.clienteRepository = clienteRepository;
        this.clienteEventoOutbox = clienteEventoOutbox;
    }

    @Transactional
    public Optional<Cliente> ejecutar(Long clienteId, ActualizarClienteDTO solicitud) {
        return clienteRepository.buscarPorIdParaActualizar(clienteId)
                .map(actual -> {
                    Cliente actualizado = new Cliente(
                            actual.getClienteId(),
                            solicitud.nombre(),
                            solicitud.genero(),
                            solicitud.edad(),
                            actual.getIdentificacion(),
                            solicitud.direccion(),
                            solicitud.telefono(),
                            actual.getContrasenaHash(),
                            solicitud.estado());

                    Cliente guardado = clienteRepository.guardar(actualizado);
                    clienteEventoOutbox.registrar(guardado);
                    return guardado;
                });
    }

}
