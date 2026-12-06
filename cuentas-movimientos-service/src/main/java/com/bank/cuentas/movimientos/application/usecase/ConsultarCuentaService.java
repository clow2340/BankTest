package com.bank.cuentas.movimientos.application.usecase;

import com.bank.cuentas.movimientos.domain.model.Cuenta;
import com.bank.cuentas.movimientos.domain.port.CuentaRepository;

import java.util.Optional;

public class ConsultarCuentaService {

    private final CuentaRepository cuentaRepository;

    public ConsultarCuentaService(CuentaRepository cuentaRepository) {
        this.cuentaRepository = cuentaRepository;
    }

    public Optional<Cuenta> buscarPorNumeroCuenta(String numeroCuenta) {
        return cuentaRepository.buscarPorNumeroCuenta(numeroCuenta);
    }
}
