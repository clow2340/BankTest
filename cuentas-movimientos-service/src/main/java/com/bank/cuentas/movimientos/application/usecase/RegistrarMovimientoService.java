package com.bank.cuentas.movimientos.application.usecase;

import com.bank.cuentas.movimientos.domain.exception.SaldoFueraDeRangoException;
import com.bank.cuentas.movimientos.domain.model.Cuenta;
import com.bank.cuentas.movimientos.domain.model.Movimiento;
import com.bank.cuentas.movimientos.domain.model.TipoMovimiento;
import com.bank.cuentas.movimientos.domain.port.CuentaRepository;
import com.bank.cuentas.movimientos.domain.port.MovimientoRepository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

public class RegistrarMovimientoService {

    private final CuentaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;

    public RegistrarMovimientoService(
            CuentaRepository cuentaRepository,
            MovimientoRepository movimientoRepository) {
        this.cuentaRepository = cuentaRepository;
        this.movimientoRepository = movimientoRepository;
    }

    @Transactional
    public Optional<Movimiento> ejecutar(String numeroCuenta, BigDecimal valor) {
        return cuentaRepository.buscarPorNumeroCuentaParaActualizar(numeroCuenta)
                .map(cuenta -> registrar(cuenta, valor));
    }

    private Movimiento registrar(Cuenta cuenta, BigDecimal valor) {
        cuenta.aplicarMovimiento(valor);

        BigDecimal saldo = cuenta.getSaldoDisponible();
        if (saldo.setScale(2, RoundingMode.UNNECESSARY).precision() > 19) {
            throw new SaldoFueraDeRangoException();
        }

        TipoMovimiento tipo = valor.signum() > 0
                ? TipoMovimiento.DEPOSITO
                : TipoMovimiento.RETIRO;

        Movimiento movimiento = new Movimiento(
                null,
                cuenta.getNumeroCuenta(),
                LocalDateTime.now(ZoneOffset.UTC),
                tipo,
                valor,
                saldo);

        cuentaRepository.guardar(cuenta);
        return movimientoRepository.guardar(movimiento);
    }
}
