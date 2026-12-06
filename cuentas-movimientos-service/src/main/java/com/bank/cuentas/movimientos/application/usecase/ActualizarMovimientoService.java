package com.bank.cuentas.movimientos.application.usecase;

import com.bank.cuentas.movimientos.domain.port.MovimientoRepository;

public class ActualizarMovimientoService {

    private final MovimientoRepository movimientoRepository;

    public ActualizarMovimientoService(MovimientoRepository movimientoRepository) {
        this.movimientoRepository = movimientoRepository;
    }

    public boolean ejecutar(Long id, String descripcion) {
        return movimientoRepository.actualizarDescripcion(id, descripcion.trim());
    }
}
