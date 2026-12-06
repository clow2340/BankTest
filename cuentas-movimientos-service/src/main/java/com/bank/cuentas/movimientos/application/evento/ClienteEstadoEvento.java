package com.bank.cuentas.movimientos.application.evento;

import java.util.UUID;

public record ClienteEstadoEvento(
        UUID eventoId,
        Long clienteId,
        long revision,
        String nombre,
        Boolean activo) {
}
