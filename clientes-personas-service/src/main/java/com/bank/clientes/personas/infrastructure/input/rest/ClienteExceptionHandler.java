package com.bank.clientes.personas.infrastructure.input.rest;

import com.bank.clientes.personas.domain.exception.ClienteYaExisteException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ClienteExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail manejarValidacion(MethodArgumentNotValidException exception) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Revisa los campos de la solicitud");

        var errores = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new ErrorCampo(error.getField(), error.getDefaultMessage()))
                .toList();

        problema.setProperty("errores", errores);
        return problema;
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ProblemDetail manejarParametrosInvalidos(HandlerMethodValidationException exception) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                exception.getStatusCode(), "Revisa los parametros de la solicitud");

        var errores = exception.getParameterValidationResults().stream()
                .flatMap(resultado -> resultado.getResolvableErrors().stream()
                        .map(error -> new ErrorCampo(
                                resultado.getMethodParameter().getParameterName(), error.getDefaultMessage())))
                .toList();

        problema.setProperty("errores", errores);
        return problema;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail manejarTipoInvalido(MethodArgumentTypeMismatchException exception) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Revisa los parametros de la solicitud");
        problema.setProperty("errores", java.util.List.of(
                new ErrorCampo(exception.getName(), "El formato del parametro no es valido")));
        return problema;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail manejarJsonInvalido() {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "El cuerpo debe ser un JSON válido");
    }

    @ExceptionHandler(ClienteYaExisteException.class)
    public ProblemDetail manejarClienteDuplicado() {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, "Ya existe un cliente con esa identificación");
    }

    private record ErrorCampo(String campo, String mensaje) {
    }
}
