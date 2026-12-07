package com.bank.cuentas.movimientos.infrastructure.input.rest;

import com.bank.cuentas.movimientos.application.usecase.ActualizarMovimientoService;
import com.bank.cuentas.movimientos.application.usecase.ConsultarMovimientoService;
import com.bank.cuentas.movimientos.application.usecase.RegistrarMovimientoService;
import com.bank.cuentas.movimientos.domain.exception.CuentaInactivaException;
import com.bank.cuentas.movimientos.domain.exception.SaldoFueraDeRangoException;
import com.bank.cuentas.movimientos.domain.exception.SaldoNoDisponibleException;
import com.bank.cuentas.movimientos.domain.model.Movimiento;
import com.bank.cuentas.movimientos.domain.model.TipoMovimiento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/movimientos")
public class MovimientoController {

        private final RegistrarMovimientoService registrarMovimientoService;
        private final ConsultarMovimientoService consultarMovimientoService;
        private final ActualizarMovimientoService actualizarMovimientoService;

        public MovimientoController(
                        RegistrarMovimientoService registrarMovimientoService,
                        ConsultarMovimientoService consultarMovimientoService,
                        ActualizarMovimientoService actualizarMovimientoService) {
                this.registrarMovimientoService = registrarMovimientoService;
                this.consultarMovimientoService = consultarMovimientoService;
                this.actualizarMovimientoService = actualizarMovimientoService;
        }

        @PostMapping
        public ResponseEntity<?> registrar(
                        @Valid @RequestBody RegistrarMovimientoDTO solicitud) {
                if (solicitud.valor().signum() == 0) {
                        return ResponseEntity.of(ProblemDetail.forStatusAndDetail(
                                        HttpStatus.BAD_REQUEST, "El valor del movimiento no puede ser cero")).build();
                }

                return registrarMovimientoService
                                .ejecutar(solicitud.numeroCuenta().trim(), solicitud.valor())
                                .map(MovimientoController::aRespuesta)
                                .<ResponseEntity<?>>map(respuesta -> ResponseEntity.status(HttpStatus.CREATED).body(respuesta))
                                .orElseGet(() -> ResponseEntity.of(ProblemDetail.forStatusAndDetail(
                                                HttpStatus.NOT_FOUND, "La cuenta no existe")).build());

        }

        @GetMapping("/{id}")
        public ResponseEntity<MovimientoResponseDTO> consultar(@PathVariable("id") @Positive Long id) {
                return ResponseEntity.of(
                                consultarMovimientoService.buscarPorId(id)
                                                .map(MovimientoController::aRespuesta));
        }

        @PatchMapping("/{id}")
        public ResponseEntity<Void> actualizar(
                        @PathVariable("id") @Positive Long id,
                        @Valid @RequestBody ActualizarMovimientoDTO solicitud) {
                if (actualizarMovimientoService.ejecutar(id, solicitud.descripcion())) {
                        return ResponseEntity.noContent().build();
                }

                return ResponseEntity.notFound().build();
        }

        @ExceptionHandler({
                        SaldoNoDisponibleException.class,
                        CuentaInactivaException.class,
                        SaldoFueraDeRangoException.class
        })
        public ProblemDetail manejarConflicto(RuntimeException exception) {
                return ProblemDetail.forStatusAndDetail(
                                HttpStatus.CONFLICT, exception.getMessage());
        }

        public record RegistrarMovimientoDTO(
                        @NotBlank @Size(max = 50)
                        @Pattern(regexp = "[^\\p{Cc}\\p{Cs}]*", message = "No se permiten caracteres de control")
                        String numeroCuenta,
                        @NotNull @Digits(integer = 17, fraction = 2) BigDecimal valor) {
        }

        public record MovimientoResponseDTO(
                        Long id,
                        String numeroCuenta,
                        LocalDateTime fecha,
                        TipoMovimiento tipoMovimiento,
                        BigDecimal valor,
                        BigDecimal saldoDisponible) {
        }

        private static MovimientoResponseDTO aRespuesta(Movimiento movimiento) {
                return new MovimientoResponseDTO(
                                movimiento.getId(),
                                movimiento.getNumeroCuenta(),
                                movimiento.getFecha(),
                                movimiento.getTipoMovimiento(),
                                movimiento.getValor(),
                                movimiento.getSaldoDisponible());
        }

        public record ActualizarMovimientoDTO(
                        @NotBlank @Size(max = 255)
                        @Pattern(regexp = "[^\\p{Cc}\\p{Cs}]*", message = "No se permiten caracteres de control")
                        String descripcion) {
        }
}
