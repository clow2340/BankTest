package com.bank.clientes.personas.infrastructure.output.persistence;

import com.bank.clientes.personas.domain.exception.ClienteYaExisteException;
import com.bank.clientes.personas.domain.model.Cliente;
import com.bank.clientes.personas.domain.port.ClienteRepository;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ClienteRepositoryAdapter implements ClienteRepository {

    private final ClienteJpaRepository jpaRepository;

    public ClienteRepositoryAdapter(ClienteJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Cliente guardar(Cliente cliente) {
        ClienteJpaEntity entity = new ClienteJpaEntity();
        entity.setClienteId(cliente.getClienteId());
        entity.setNombre(cliente.getNombre());
        entity.setGenero(cliente.getGenero());
        entity.setEdad(cliente.getEdad());
        entity.setIdentificacion(cliente.getIdentificacion());
        entity.setDireccion(cliente.getDireccion());
        entity.setTelefono(cliente.getTelefono());
        entity.setContrasenaHash(cliente.getContrasenaHash());
        entity.setEstado(cliente.isEstado());

        try {
            return toDomain(jpaRepository.saveAndFlush(entity));
        } catch (DataIntegrityViolationException exception) {
            for (Throwable causa = exception; causa != null; causa = causa.getCause()) {
                if (causa instanceof ConstraintViolationException violacion) {
                    String restriccion = violacion.getConstraintName();
                    if ("uk_clientes_identificacion".equalsIgnoreCase(restriccion)
                            || (restriccion != null && restriccion.endsWith(".uk_clientes_identificacion"))) {
                        throw new ClienteYaExisteException(cliente.getIdentificacion());
                    }
                }
            }
            throw exception;
        }

    }

    @Override
    public Optional<Cliente> buscarPorId(Long clienteId) {
        return jpaRepository.findById(clienteId).map(this::toDomain);
    }

    @Override
    public Optional<Cliente> buscarPorIdentificacion(String identificacion) {
        return jpaRepository.findByIdentificacion(identificacion).map(this::toDomain);
    }

    @Override
    public List<Cliente> buscarTodos() {
        return jpaRepository.findAll()
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void eliminarPorId(Long clienteId) {
        jpaRepository.deleteById(clienteId);
    }

    @Override
    public boolean desactivarPorId(Long clienteId) {
        return jpaRepository.desactivarPorId(clienteId) > 0;
    }

    @Override
    public Optional<Cliente> buscarPorIdParaActualizar(Long clienteId) {
        return jpaRepository.buscarPorIdParaActualizar(clienteId)
                .map(this::toDomain);
    }

    private Cliente toDomain(ClienteJpaEntity entity) {
        return new Cliente(
                entity.getClienteId(),
                entity.getNombre(),
                entity.getGenero(),
                entity.getEdad(),
                entity.getIdentificacion(),
                entity.getDireccion(),
                entity.getTelefono(),
                entity.getContrasenaHash(),
                entity.isEstado());
    }
}
