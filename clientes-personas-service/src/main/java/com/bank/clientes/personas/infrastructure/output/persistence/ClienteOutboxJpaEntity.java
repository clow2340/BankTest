package com.bank.clientes.personas.infrastructure.output.persistence;

import com.bank.clientes.personas.application.evento.ClienteEstadoEvento;
import com.bank.clientes.personas.domain.model.Cliente;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "cliente_outbox")
public class ClienteOutboxJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long revision;

    @Column(name = "evento_id", nullable = false, unique = true, length = 36)
    private String eventoId;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private boolean activo;

    @Column(nullable = false)
    private boolean publicado;

    protected ClienteOutboxJpaEntity() {
    }

    ClienteOutboxJpaEntity(Cliente cliente) {
        this.eventoId = UUID.randomUUID().toString();
        this.clienteId = cliente.getClienteId();
        this.nombre = cliente.getNombre();
        this.activo = cliente.isEstado();
        this.publicado = false;
    }

    ClienteEstadoEvento aEvento() {
        return new ClienteEstadoEvento(        UUID.fromString(eventoId), clienteId, revision, nombre, activo
        );
    }
}
