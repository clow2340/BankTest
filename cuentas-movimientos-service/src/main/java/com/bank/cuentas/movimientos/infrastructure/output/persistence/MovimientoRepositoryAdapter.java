package com.bank.cuentas.movimientos.infrastructure.output.persistence;

import com.bank.cuentas.movimientos.domain.model.Movimiento;
import com.bank.cuentas.movimientos.domain.port.MovimientoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class MovimientoRepositoryAdapter implements MovimientoRepository {

    private final MovimientoJpaRepository jpaRepository;

    public MovimientoRepositoryAdapter(MovimientoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Movimiento guardar(Movimiento movimiento) {
        return jpaRepository.save(new MovimientoJpaEntity(movimiento)).aDominio();
    }

    @Override
    public List<Movimiento> buscarPorCuentaYFechaEntre(
            String numeroCuenta,
            LocalDateTime fechaInicio,
            LocalDateTime fechaFin) {
        return jpaRepository
                .findByNumeroCuentaAndFechaBetweenOrderByFechaAscIdAsc(
                        numeroCuenta, fechaInicio, fechaFin)
                .stream()
                .map(entidad -> entidad.aDominio())
                .toList();
    }

    @Override
    public Optional<Movimiento> buscarPorId(Long id) {
        return jpaRepository.findById(id).map(entidad -> entidad.aDominio());
    }

    @Override
    public boolean actualizarDescripcion(Long id, String descripcion) {
        return jpaRepository.actualizarDescripcion(id, descripcion) > 0
                || jpaRepository.existsById(id);
    }

}
