package com.bank.clientes.personas.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.bank.clientes.personas.application.port.out.ClienteEventoOutbox;
import com.bank.clientes.personas.domain.model.Cliente;
import com.bank.clientes.personas.domain.port.ClienteRepository;

public class EliminarClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteEventoOutbox clienteEventoOutbox;

    public EliminarClienteService(
            ClienteRepository clienteRepository,
            ClienteEventoOutbox clienteEventoOutbox) {
        this.clienteRepository = clienteRepository;
        this.clienteEventoOutbox = clienteEventoOutbox;
    }

    @Transactional
    public boolean ejecutar(Long clienteId) {
        return clienteRepository.buscarPorIdParaActualizar(clienteId)
                .map(actual -> {
                    if (actual.isEstado()) {
                        Cliente inactivo = new Cliente(
                                actual.getClienteId(),
                                actual.getNombre(),
                                actual.getGenero(),
                                actual.getEdad(),
                                actual.getIdentificacion(),
                                actual.getDireccion(),
                                actual.getTelefono(),
                                actual.getContrasenaHash(),
                                false);

                        Cliente guardado = clienteRepository.guardar(inactivo);
                        clienteEventoOutbox.registrar(guardado);
                    }

                    return true;
                })
                .orElse(false);
    }

}
