package com.bank.cuentas.movimientos.infrastructure.output.persistence;

import com.bank.cuentas.movimientos.domain.exception.CuentaYaExisteException;
import com.bank.cuentas.movimientos.domain.model.Cuenta;
import com.bank.cuentas.movimientos.domain.port.CuentaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Repository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Repository
public class CuentaRepositoryAdapter implements CuentaRepository {

    private final CuentaJpaRepository jpaRepository;

    private final EntityManager entityManager;

    public CuentaRepositoryAdapter(
            CuentaJpaRepository jpaRepository,
            EntityManager entityManager) {
        this.jpaRepository = jpaRepository;
        this.entityManager = entityManager;
    }

    @Override
    public Cuenta guardar(Cuenta cuenta) {
        return jpaRepository.save(new CuentaJpaEntity(cuenta)).aDominio();
    }

    @Override
    public Optional<Cuenta> buscarPorNumeroCuenta(String numeroCuenta) {
        return jpaRepository.findById(numeroCuenta).map(entidad -> entidad.aDominio());
    }

    @Override
    public List<Cuenta> buscarPorClienteId(Long clienteId) {
        return jpaRepository.findAllByClienteId(clienteId).stream()
                .map(entidad -> entidad.aDominio())
                .toList();
    }

    @Override
    @Transactional
    public Cuenta crear(Cuenta cuenta) {
        CuentaJpaEntity entity = new CuentaJpaEntity(cuenta);

        try {
            entityManager.persist(entity);
            entityManager.flush();
            return entity.aDominio();
        } catch (PersistenceException exception) {
            for (Throwable causa = exception; causa != null; causa = causa.getCause()) {
                if (causa instanceof SQLException sql && sql.getErrorCode() == 1062) {
                    throw new CuentaYaExisteException(exception);
                }
            }
            throw exception;
        }
    }

    @ExceptionHandler(CuentaYaExisteException.class)
    public ProblemDetail manejarCuentaDuplicada(CuentaYaExisteException exception) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, exception.getMessage());
    }

    @Override
    public boolean actualizarEstado(String numeroCuenta, boolean estado) {
        return jpaRepository.actualizarEstado(numeroCuenta, estado) > 0;
    }

    @Override
    public Optional<Cuenta> buscarPorNumeroCuentaParaActualizar(String numeroCuenta) {
        return jpaRepository.buscarPorNumeroCuentaParaActualizar(numeroCuenta)
                .map(entidad -> entidad.aDominio());
    }

}
