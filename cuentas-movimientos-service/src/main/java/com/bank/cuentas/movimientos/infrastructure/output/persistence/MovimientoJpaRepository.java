package com.bank.cuentas.movimientos.infrastructure.output.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

public interface MovimientoJpaRepository extends JpaRepository<MovimientoJpaEntity, Long> {

    List<MovimientoJpaEntity> findByNumeroCuentaAndFechaBetweenOrderByFechaAscIdAsc(
            String numeroCuenta,
            LocalDateTime fechaInicio,
            LocalDateTime fechaFin);

    @Transactional
    @Modifying
    @Query("""
            update MovimientoJpaEntity m
            set m.descripcion = :descripcion
            where m.id = :id
            """)
    int actualizarDescripcion(
            @Param("id") Long id,
            @Param("descripcion") String descripcion);

}
