package com.bank.clientes.personas.infrastructure.output.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface ClienteJpaRepository
                extends JpaRepository<ClienteJpaEntity, Long> {

        Optional<ClienteJpaEntity> findByIdentificacion(String identificacion);

        @Transactional
        @Modifying
        @Query("""
                        update ClienteJpaEntity c
                        set c.estado = false
                        where c.clienteId = :clienteId
                        """)
        int desactivarPorId(@Param("clienteId") Long clienteId);

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("select c from ClienteJpaEntity c where c.clienteId = :clienteId")
        Optional<ClienteJpaEntity> buscarPorIdParaActualizar(
                        @Param("clienteId") Long clienteId);

}
