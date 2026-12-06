package com.bank.clientes.personas.infrastructure.output.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ClienteOutboxJpaRepository
        extends JpaRepository<ClienteOutboxJpaEntity, Long> {

    List<ClienteOutboxJpaEntity> findTop20ByPublicadoFalseOrderByRevisionAsc();

    @Transactional
    @Modifying
    @Query("""
            update ClienteOutboxJpaEntity e
            set e.publicado = true
            where e.revision = :revision and e.publicado = false
            """)
    void marcarPublicado(@Param("revision") long revision);
}
