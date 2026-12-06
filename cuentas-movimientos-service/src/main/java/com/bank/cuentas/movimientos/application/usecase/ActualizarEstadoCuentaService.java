package com.bank.cuentas.movimientos.application.usecase;

import com.bank.cuentas.movimientos.domain.port.CuentaRepository;

public class ActualizarEstadoCuentaService {

    private final CuentaRepository cuentaRepository;

    public ActualizarEstadoCuentaService(CuentaRepository cuentaRepository) {
        this.cuentaRepository = cuentaRepository;
    }

    public boolean ejecutar(String numeroCuenta, boolean estado) {
        return cuentaRepository.actualizarEstado(numeroCuenta, estado);
    }
}
