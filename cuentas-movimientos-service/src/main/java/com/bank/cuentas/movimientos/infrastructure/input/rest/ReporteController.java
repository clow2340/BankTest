package com.bank.cuentas.movimientos.infrastructure.input.rest;

import com.bank.cuentas.movimientos.application.usecase.GenerarReporteService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
public class ReporteController {

    private final GenerarReporteService generarReporteService;

    public ReporteController(GenerarReporteService generarReporteService) {
        this.generarReporteService = generarReporteService;
    }

    @GetMapping("/reportes")
    public ResponseEntity<?> generar(
            @RequestParam("clienteId") Long clienteId,
            @RequestParam("fechaInicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(value = "fechaFin", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        if (fechaFin == null) {
            return ResponseEntity.of(ProblemDetail.forStatusAndDetail(
                    HttpStatus.BAD_REQUEST, "La fecha de fin (fechaFin) es obligatoria")).build();
        }
        if (fechaFin.isBefore(fechaInicio)) {
            return ResponseEntity.of(ProblemDetail.forStatusAndDetail(
                    HttpStatus.BAD_REQUEST,
                    "La fecha de fin debe ser igual o posterior a la fecha de inicio")).build();
        }
        if (clienteId <= 0) {
            return ResponseEntity.of(ProblemDetail.forStatusAndDetail(
                    HttpStatus.BAD_REQUEST, "El clienteId debe ser positivo")).build();
        }

        return ResponseEntity.of(
                generarReporteService.ejecutar(clienteId, fechaInicio, fechaFin));
    }
}
