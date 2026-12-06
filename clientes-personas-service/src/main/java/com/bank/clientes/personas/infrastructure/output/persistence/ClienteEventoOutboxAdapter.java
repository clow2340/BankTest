package com.bank.clientes.personas.infrastructure.output.persistence;

import com.bank.clientes.personas.application.port.out.ClienteEventoOutbox;
import com.bank.clientes.personas.domain.model.Cliente;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class ClienteEventoOutboxAdapter implements ClienteEventoOutbox {

    private final EntityManager entityManager;

    public ClienteEventoOutboxAdapter(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void registrar(Cliente cliente) {
        entityManager.persist(new ClienteOutboxJpaEntity(cliente));
    }
}
