package com.bank.cuentas.movimientos.application.usecase;

import com.bank.cuentas.movimientos.application.port.out.ClienteTitularRepository;
import com.bank.cuentas.movimientos.domain.model.TipoCuenta;
import com.bank.cuentas.movimientos.domain.model.TipoMovimiento;
import com.bank.cuentas.movimientos.domain.port.CuentaRepository;
import com.bank.cuentas.movimientos.domain.port.MovimientoRepository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class GenerarReporteService {

    private final ClienteTitularRepository titulares;
    private final CuentaRepository cuentas;
    private final MovimientoRepository movimientos;

    public GenerarReporteService(
            ClienteTitularRepository titulares,
            CuentaRepository cuentas,
            MovimientoRepository movimientos) {
        this.titulares = titulares;
        this.cuentas = cuentas;
        this.movimientos = movimientos;
    }

    @Transactional(readOnly = true)
    public Optional<Reporte> ejecutar(
            Long clienteId, LocalDate fechaInicio, LocalDate fechaFin) {
        LocalDateTime desde = fechaInicio.atStartOfDay();
        LocalDateTime hasta = fechaFin.plusDays(1).atStartOfDay().minusNanos(1_000);

        return titulares.buscarNombrePorId(clienteId).map(nombre -> {
            List<CuentaReporte> cuentasDelCliente = cuentas.buscarPorClienteId(clienteId)
                    .stream()
                    .map(cuenta -> {
                        List<MovimientoReporte> detalle = movimientos
                                .buscarPorCuentaYFechaEntre(
                                        cuenta.getNumeroCuenta(), desde, hasta)
                                .stream()
                                .map(movimiento -> new MovimientoReporte(
                                        movimiento.getId(),
                                        movimiento.getFecha(),
                                        movimiento.getTipoMovimiento(),
                                        movimiento.getValor(),
                                        movimiento.getSaldoDisponible(),
                                        movimiento.getDescripcion()))
                                .toList();

                        return new CuentaReporte(
                                cuenta.getNumeroCuenta(),
                                cuenta.getTipoCuenta(),
                                cuenta.getSaldoInicial(),
                                cuenta.getSaldoDisponible(),
                                cuenta.isEstado(),
                                detalle);
                    })
                    .toList();

            return new Reporte(clienteId, nombre, fechaInicio, fechaFin, cuentasDelCliente);
        });
    }

    public record Reporte(
            Long clienteId,
            String nombre,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            List<CuentaReporte> cuentas) {
    }

    public record CuentaReporte(
            String numeroCuenta,
            TipoCuenta tipoCuenta,
            BigDecimal saldoInicial,
            BigDecimal saldoDisponibleActual,
            boolean estado,
            List<MovimientoReporte> movimientos) {
    }

    public record MovimientoReporte(
            Long id,
            LocalDateTime fecha,
            TipoMovimiento tipo,
            BigDecimal valor,
            BigDecimal saldoDisponible,
            String descripcion) {
    }
}
