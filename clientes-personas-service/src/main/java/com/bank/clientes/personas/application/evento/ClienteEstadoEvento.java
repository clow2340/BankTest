package com.bank.clientes.personas.application.evento;

import java.util.UUID;

public record ClienteEstadoEvento(
        UUID eventoId,
        Long clienteId,
        long revision,
        String nombre,
        boolean activo) {
}
