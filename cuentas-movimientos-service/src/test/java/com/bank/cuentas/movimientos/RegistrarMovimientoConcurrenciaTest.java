package com.bank.cuentas.movimientos;

import com.bank.cuentas.movimientos.application.usecase.RegistrarMovimientoService;
import com.bank.cuentas.movimientos.domain.exception.SaldoNoDisponibleException;
import com.bank.cuentas.movimientos.domain.model.Cuenta;
import com.bank.cuentas.movimientos.domain.model.TipoCuenta;
import com.bank.cuentas.movimientos.domain.port.CuentaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfEnvironmentVariable(named = "MYSQL_TEST_URL", matches = ".+")
@SpringBootTest
class RegistrarMovimientoConcurrenciaTest {

    private enum ResultadoRetiro {
        REGISTRADO,
        SALDO_NO_DISPONIBLE
    }

    @Autowired
    private RegistrarMovimientoService registrarMovimientoService;

    @Autowired
    private CuentaRepository cuentaRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void soloUnRetiroSeRegistraCuandoElSaldoAlcanzaParaUno() throws Exception {
        String numeroCuenta = "IT-" + UUID.randomUUID();

        // Preparamos la cuenta directamente para aislar la prueba del alta y de
        // RabbitMQ.
        cuentaRepository.crear(new Cuenta(
                numeroCuenta, TipoCuenta.AHORROS, new BigDecimal("100.00"), true, 1L));

        var hilos = Executors.newFixedThreadPool(2);
        var preparados = new CountDownLatch(2);
        var salida = new CountDownLatch(1);

        try {
            Callable<ResultadoRetiro> retirar = () -> {
                preparados.countDown();
                if (!salida.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("No se inició la prueba concurrente");
                }

                try {
                    registrarMovimientoService
                            .ejecutar(numeroCuenta, new BigDecimal("-80.00"))
                            .orElseThrow();
                    return ResultadoRetiro.REGISTRADO;
                } catch (SaldoNoDisponibleException exception) {
                    return ResultadoRetiro.SALDO_NO_DISPONIBLE;
                }
            };

            var primero = hilos.submit(retirar);
            var segundo = hilos.submit(retirar);

            assertTrue(preparados.await(5, TimeUnit.SECONDS));
            salida.countDown();

            var resultados = List.of(
                    primero.get(15, TimeUnit.SECONDS),
                    segundo.get(15, TimeUnit.SECONDS)).stream().sorted().toList();

            assertEquals(List.of(ResultadoRetiro.REGISTRADO, ResultadoRetiro.SALDO_NO_DISPONIBLE), resultados);

            Cuenta cuenta = cuentaRepository.buscarPorNumeroCuenta(numeroCuenta)
                    .orElseThrow();
            assertEquals(0, new BigDecimal("20.00").compareTo(cuenta.getSaldoDisponible()));

            List<BigDecimal> valores = jdbcTemplate.queryForList(
                    "SELECT valor FROM movimientos WHERE numero_cuenta = ?",
                    BigDecimal.class, numeroCuenta);
            assertEquals(1, valores.size());
            assertEquals(0, new BigDecimal("-80.00").compareTo(valores.get(0)));
        } finally {
            hilos.shutdownNow();
            if (hilos.awaitTermination(15, TimeUnit.SECONDS)) {
                jdbcTemplate.update(
                        "DELETE FROM movimientos WHERE numero_cuenta = ?", numeroCuenta);
                jdbcTemplate.update(
                        "DELETE FROM cuentas WHERE numero_cuenta = ?", numeroCuenta);
            }
        }
    }
}
