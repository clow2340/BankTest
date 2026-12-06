package com.bank.cuentas.movimientos.application.port.out;

import java.util.Optional;

public interface ClienteTitularRepository {

    boolean estaActivo(Long clienteId);

    Optional<String> buscarNombrePorId(Long clienteId);
}
