package com.bank.cuentas.movimientos.application.usecase;

import com.bank.cuentas.movimientos.domain.model.Movimiento;
import com.bank.cuentas.movimientos.domain.port.MovimientoRepository;

import java.util.Optional;

public class ConsultarMovimientoService {

    private final MovimientoRepository movimientoRepository;

    public ConsultarMovimientoService(MovimientoRepository movimientoRepository) {
        this.movimientoRepository = movimientoRepository;
    }

    public Optional<Movimiento> buscarPorId(Long id) {
        return movimientoRepository.buscarPorId(id);
    }
}
