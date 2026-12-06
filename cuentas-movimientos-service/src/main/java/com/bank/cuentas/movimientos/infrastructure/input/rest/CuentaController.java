package com.bank.cuentas.movimientos.infrastructure.input.rest;

import com.bank.cuentas.movimientos.application.dto.CrearCuentaDTO;
import com.bank.cuentas.movimientos.application.usecase.ActualizarEstadoCuentaService;
import com.bank.cuentas.movimientos.application.usecase.ConsultarCuentaService;
import com.bank.cuentas.movimientos.application.usecase.CrearCuentaService;
import com.bank.cuentas.movimientos.domain.exception.CuentaYaExisteException;
import com.bank.cuentas.movimientos.domain.exception.TitularNoDisponibleException;
import com.bank.cuentas.movimientos.domain.model.Cuenta;
import com.bank.cuentas.movimientos.domain.model.TipoCuenta;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/cuentas")
public class CuentaController {

    private final CrearCuentaService crearCuentaService;
    private final ConsultarCuentaService consultarCuentaService;
    private final ActualizarEstadoCuentaService actualizarEstadoCuentaService;

    public CuentaController(CrearCuentaService crearCuentaService,
            ConsultarCuentaService consultarCuentaService,
            ActualizarEstadoCuentaService actualizarEstadoCuentaService) {
        this.crearCuentaService = crearCuentaService;
        this.consultarCuentaService = consultarCuentaService;
        this.actualizarEstadoCuentaService = actualizarEstadoCuentaService;
    }

    @PostMapping
    public ResponseEntity<CuentaResponseDTO> crear(
            @Valid @RequestBody CrearCuentaDTO solicitud) {
        Cuenta cuenta = crearCuentaService.ejecutar(solicitud);

        return ResponseEntity.status(HttpStatus.CREATED).body(aRespuesta(cuenta));
    }

    @GetMapping("/{numeroCuenta}")
    public ResponseEntity<?> consultar(
            @PathVariable("numeroCuenta") String numeroCuenta) {
        return consultarCuentaService.buscarPorNumeroCuenta(numeroCuenta)
                .<ResponseEntity<?>>map(cuenta -> ResponseEntity.ok(aRespuesta(cuenta)))
                .orElseGet(() -> ResponseEntity.of(ProblemDetail.forStatusAndDetail(
                        HttpStatus.NOT_FOUND, "La cuenta no existe")).build());
    }

    private static CuentaResponseDTO aRespuesta(Cuenta cuenta) {
        return new CuentaResponseDTO(
                cuenta.getNumeroCuenta(),
                cuenta.getTipoCuenta(),
                cuenta.getSaldoInicial(),
                cuenta.getSaldoDisponible(),
                cuenta.isEstado(),
                cuenta.getClienteId());
    }

    @PutMapping("/{numeroCuenta}/estado")
    public ResponseEntity<?> actualizarEstado(
            @PathVariable("numeroCuenta") String numeroCuenta,
            @Valid @RequestBody ActualizarEstadoCuentaDTO solicitud) {
        if (actualizarEstadoCuentaService.ejecutar(numeroCuenta, solicitud.estado())) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.of(ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, "La cuenta no existe")).build();
    }

    public record ActualizarEstadoCuentaDTO(@NotNull Boolean estado) {
    }

    public record CuentaResponseDTO(
            String numeroCuenta,
            TipoCuenta tipoCuenta,
            BigDecimal saldoInicial,
            BigDecimal saldoDisponible,
            boolean estado,
            Long clienteId) {
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail manejarValidacion(MethodArgumentNotValidException exception) {
        String detalle = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(". "));
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detalle);
    }

    @ExceptionHandler(TitularNoDisponibleException.class)
    public ProblemDetail manejarTitularNoDisponible(TitularNoDisponibleException exception) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(CuentaYaExisteException.class)
    public ProblemDetail manejarCuentaDuplicada(CuentaYaExisteException exception) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, exception.getMessage());
    }

}
