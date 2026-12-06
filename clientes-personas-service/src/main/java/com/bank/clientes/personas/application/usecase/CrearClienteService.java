package com.bank.clientes.personas.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.bank.clientes.personas.application.dto.CrearClienteDTO;
import com.bank.clientes.personas.application.port.out.ClienteEventoOutbox;
import com.bank.clientes.personas.application.port.out.PasswordHasher;
import com.bank.clientes.personas.domain.exception.ClienteYaExisteException;
import com.bank.clientes.personas.domain.model.Cliente;
import com.bank.clientes.personas.domain.port.ClienteRepository;

public class CrearClienteService implements CrearClienteUseCase {

    private final ClienteRepository clienteRepository;
    private final PasswordHasher passwordHasher;
    private final ClienteEventoOutbox clienteEventoOutbox;

    public CrearClienteService(
            ClienteRepository clienteRepository,
            PasswordHasher passwordHasher,
            ClienteEventoOutbox clienteEventoOutbox) {
        this.clienteRepository = clienteRepository;
        this.passwordHasher = passwordHasher;
        this.clienteEventoOutbox = clienteEventoOutbox;
    }

    @Override
    @Transactional
    public Cliente ejecutar(CrearClienteDTO dto) {

        String identificacion = dto.identificacion().trim();

        if (clienteRepository.buscarPorIdentificacion(identificacion).isPresent()) {
            throw new ClienteYaExisteException(dto.identificacion());
        }

        String contrasenaHash = passwordHasher.hash(dto.contrasena());

        Cliente cliente = new Cliente(
                null,
                dto.nombre(),
                dto.genero(),
                dto.edad(),
                dto.identificacion(),
                dto.direccion(),
                dto.telefono(),
                contrasenaHash,
                true);

        Cliente clienteGuardado = clienteRepository.guardar(cliente);
        clienteEventoOutbox.registrar(clienteGuardado);
        return clienteGuardado;
    }
}
