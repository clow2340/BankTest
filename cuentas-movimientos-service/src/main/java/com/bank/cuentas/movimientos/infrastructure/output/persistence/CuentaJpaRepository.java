package com.bank.cuentas.movimientos.infrastructure.output.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface CuentaJpaRepository extends JpaRepository<CuentaJpaEntity, String> {

        List<CuentaJpaEntity> findAllByClienteId(Long clienteId);

        @Transactional
        @Modifying
        @Query("""
                        update CuentaJpaEntity c
                        set c.estado = :estado
                        where c.numeroCuenta = :numeroCuenta
                        """)
        int actualizarEstado(
                        @Param("numeroCuenta") String numeroCuenta,
                        @Param("estado") boolean estado);

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("select c from CuentaJpaEntity c where c.numeroCuenta = :numeroCuenta")
        Optional<CuentaJpaEntity> buscarPorNumeroCuentaParaActualizar(
                        @Param("numeroCuenta") String numeroCuenta);

}
