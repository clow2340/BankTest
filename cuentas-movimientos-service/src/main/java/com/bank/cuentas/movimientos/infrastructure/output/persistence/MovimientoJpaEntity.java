package com.bank.cuentas.movimientos.infrastructure.output.persistence;

import com.bank.cuentas.movimientos.domain.model.Movimiento;
import com.bank.cuentas.movimientos.domain.model.TipoMovimiento;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimientos")
public class MovimientoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_cuenta", nullable = false, length = 50)
    private String numeroCuenta;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_movimiento", nullable = false)
    private TipoMovimiento tipoMovimiento;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal valor;

    @Column(name = "saldo_disponible", nullable = false, precision = 19, scale = 2)
    private BigDecimal saldoDisponible;

    @Column(length = 255)
    private String descripcion;

    protected MovimientoJpaEntity() {
    }

    MovimientoJpaEntity(Movimiento movimiento) {
        this.id = movimiento.getId();
        this.numeroCuenta = movimiento.getNumeroCuenta();
        this.fecha = movimiento.getFecha();
        this.tipoMovimiento = movimiento.getTipoMovimiento();
        this.valor = movimiento.getValor();
        this.saldoDisponible = movimiento.getSaldoDisponible();
        this.descripcion = movimiento.getDescripcion();
    }

    Movimiento aDominio() {
        Movimiento movimiento = new Movimiento(
                id, numeroCuenta, fecha, tipoMovimiento, valor, saldoDisponible);
        movimiento.cambiarDescripcion(descripcion);
        return movimiento;
    }

}
