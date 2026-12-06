package com.bank.cuentas.movimientos.infrastructure.output.persistence;

import com.bank.cuentas.movimientos.domain.model.Cuenta;
import com.bank.cuentas.movimientos.domain.model.TipoCuenta;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "cuentas")
public class CuentaJpaEntity {

    @Id
    @Column(name = "numero_cuenta", length = 50)
    private String numeroCuenta;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_cuenta", nullable = false)
    private TipoCuenta tipoCuenta;

    @Column(name = "saldo_inicial", nullable = false, precision = 19, scale = 2)
    private BigDecimal saldoInicial;

    @Column(name = "saldo_disponible", nullable = false, precision = 19, scale = 2)
    private BigDecimal saldoDisponible;

    @Column(nullable = false)
    private boolean estado;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    protected CuentaJpaEntity() {
    }

    CuentaJpaEntity(Cuenta cuenta) {
        this.numeroCuenta = cuenta.getNumeroCuenta();
        this.tipoCuenta = cuenta.getTipoCuenta();
        this.saldoInicial = cuenta.getSaldoInicial();
        this.saldoDisponible = cuenta.getSaldoDisponible();
        this.estado = cuenta.isEstado();
        this.clienteId = cuenta.getClienteId();
    }

    Cuenta aDominio() {
        return Cuenta.restaurar(
                numeroCuenta, tipoCuenta, saldoInicial,
                estado, clienteId, saldoDisponible);
    }
}
