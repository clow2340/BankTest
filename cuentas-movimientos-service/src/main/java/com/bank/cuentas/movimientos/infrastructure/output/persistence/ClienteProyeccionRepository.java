package com.bank.cuentas.movimientos.infrastructure.output.persistence;

import com.bank.cuentas.movimientos.application.evento.ClienteEstadoEvento;
import com.bank.cuentas.movimientos.application.port.out.ClienteTitularRepository;

import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class ClienteProyeccionRepository implements ClienteTitularRepository {

    private final JdbcTemplate jdbcTemplate;

    public ClienteProyeccionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void aplicar(ClienteEstadoEvento evento) {
        jdbcTemplate.update("""
                INSERT INTO cliente_proyeccion (cliente_id, nombre, activo, revision)
                VALUES (?, ?, ?, ?) AS entrante
                ON DUPLICATE KEY UPDATE
                    nombre = IF(entrante.revision > cliente_proyeccion.revision, entrante.nombre, cliente_proyeccion.nombre),
                    activo = IF(entrante.revision > cliente_proyeccion.revision, entrante.activo, cliente_proyeccion.activo),
                    revision = GREATEST(cliente_proyeccion.revision, entrante.revision)
                """,
                evento.clienteId(),
                evento.nombre(),
                evento.activo(),
                evento.revision());
    }

    @Override
    public boolean estaActivo(Long clienteId) {
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject("""
                SELECT EXISTS (
                    SELECT 1
                    FROM cliente_proyeccion
                    WHERE cliente_id = ? AND activo = TRUE
                )
                """, Boolean.class, clienteId));
    }

    @Override
    public Optional<String> buscarNombrePorId(Long clienteId) {
        return jdbcTemplate.query("""
                SELECT nombre
                FROM cliente_proyeccion
                WHERE cliente_id = ?
                """,
                (fila, indice) -> fila.getString("nombre"),
                clienteId).stream().findFirst();
    }

}
