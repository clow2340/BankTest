package com.bank.cuentas.movimientos.domain.port;

import com.bank.cuentas.movimientos.domain.model.Movimiento;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MovimientoRepository {

        Movimiento guardar(Movimiento movimiento);

        List<Movimiento> buscarPorCuentaYFechaEntre(
                        String numeroCuenta,
                        LocalDateTime fechaInicio,
                        LocalDateTime fechaFin);

        Optional<Movimiento> buscarPorId(Long id);

        boolean actualizarDescripcion(Long id, String descripcion);

}
