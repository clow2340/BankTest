package com.bank.cuentas.movimientos.domain.port;

import com.bank.cuentas.movimientos.domain.model.Cuenta;

import java.util.List;
import java.util.Optional;

public interface CuentaRepository {

    Cuenta crear(Cuenta cuenta);

    Cuenta guardar(Cuenta cuenta);

    Optional<Cuenta> buscarPorNumeroCuenta(String numeroCuenta);

    List<Cuenta> buscarPorClienteId(Long clienteId);

    boolean actualizarEstado(String numeroCuenta, boolean estado);

    Optional<Cuenta> buscarPorNumeroCuentaParaActualizar(String numeroCuenta);
}
