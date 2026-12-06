package com.bank.cuentas.movimientos.infrastructure.config;

import com.bank.cuentas.movimientos.application.port.out.ClienteTitularRepository;
import com.bank.cuentas.movimientos.application.usecase.ActualizarEstadoCuentaService;
import com.bank.cuentas.movimientos.application.usecase.ActualizarMovimientoService;
import com.bank.cuentas.movimientos.application.usecase.ConsultarCuentaService;
import com.bank.cuentas.movimientos.application.usecase.ConsultarMovimientoService;
import com.bank.cuentas.movimientos.application.usecase.CrearCuentaService;
import com.bank.cuentas.movimientos.application.usecase.GenerarReporteService;
import com.bank.cuentas.movimientos.application.usecase.RegistrarMovimientoService;
import com.bank.cuentas.movimientos.domain.port.CuentaRepository;
import com.bank.cuentas.movimientos.domain.port.MovimientoRepository;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CuentaUseCaseConfiguration {

    @Bean
    public CrearCuentaService crearCuentaService(
            CuentaRepository cuentaRepository,
            ClienteTitularRepository clienteTitularRepository) {
        return new CrearCuentaService(cuentaRepository, clienteTitularRepository);
    }

    @Bean
    public ConsultarCuentaService consultarCuentaService(CuentaRepository cuentaRepository) {
        return new ConsultarCuentaService(cuentaRepository);
    }

    @Bean
    public ActualizarEstadoCuentaService actualizarEstadoCuentaService(
            CuentaRepository cuentaRepository) {
        return new ActualizarEstadoCuentaService(cuentaRepository);
    }

    @Bean
    public RegistrarMovimientoService registrarMovimientoService(
            CuentaRepository cuentaRepository,
            MovimientoRepository movimientoRepository) {
        return new RegistrarMovimientoService(cuentaRepository, movimientoRepository);
    }

    @Bean
    public ConsultarMovimientoService consultarMovimientoService(
            MovimientoRepository movimientoRepository) {
        return new ConsultarMovimientoService(movimientoRepository);
    }

    @Bean
    public ActualizarMovimientoService actualizarMovimientoService(
            MovimientoRepository movimientoRepository) {
        return new ActualizarMovimientoService(movimientoRepository);
    }

    @Bean
    public GenerarReporteService generarReporteService(
            ClienteTitularRepository clienteTitularRepository,
            CuentaRepository cuentaRepository,
            MovimientoRepository movimientoRepository) {
        return new GenerarReporteService(
                clienteTitularRepository, cuentaRepository, movimientoRepository);
    }

}
