package com.bank.cuentas.movimientos.application.usecase;

import com.bank.cuentas.movimientos.application.dto.CrearCuentaDTO;
import com.bank.cuentas.movimientos.application.port.out.ClienteTitularRepository;
import com.bank.cuentas.movimientos.domain.exception.TitularNoDisponibleException;
import com.bank.cuentas.movimientos.domain.model.Cuenta;
import com.bank.cuentas.movimientos.domain.port.CuentaRepository;

public class CrearCuentaService {

    private final CuentaRepository cuentaRepository;
    private final ClienteTitularRepository clienteTitularRepository;

    public CrearCuentaService(
            CuentaRepository cuentaRepository,
            ClienteTitularRepository clienteTitularRepository) {
        this.cuentaRepository = cuentaRepository;
        this.clienteTitularRepository = clienteTitularRepository;
    }

    public Cuenta ejecutar(CrearCuentaDTO solicitud) {
        if (!clienteTitularRepository.estaActivo(solicitud.clienteId())) {
            throw new TitularNoDisponibleException();
        }
        Cuenta cuenta = new Cuenta(
                solicitud.numeroCuenta(),
                solicitud.tipoCuenta(),
                solicitud.saldoInicial(),
                true,
                solicitud.clienteId());

        return cuentaRepository.crear(cuenta);
    }
}
