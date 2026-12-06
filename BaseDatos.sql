CREATE DATABASE IF NOT EXISTS bank_test CHARACTER SET utf8mb4;
USE bank_test;

CREATE TABLE IF NOT EXISTS clientes (
   cliente_id BIGINT NOT NULL AUTO_INCREMENT,
   nombre VARCHAR(255) NOT NULL,
   genero VARCHAR(255) NOT NULL,
   edad INT NOT NULL,
   identificacion VARCHAR(255) NOT NULL,
   direccion VARCHAR(255) NOT NULL,
   telefono VARCHAR(255) NOT NULL,
   contrasena_hash VARCHAR(255) NOT NULL,
   estado BOOLEAN NOT NULL,
   PRIMARY KEY (cliente_id),
   CONSTRAINT uk_clientes_identificacion UNIQUE (identificacion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS cuentas (
   numero_cuenta VARCHAR(50) NOT NULL,
   tipo_cuenta ENUM('AHORROS', 'CORRIENTE') NOT NULL,
   saldo_inicial DECIMAL(19,2) NOT NULL,
   saldo_disponible DECIMAL(19,2) NOT NULL,
   estado BOOLEAN NOT NULL,
   cliente_id BIGINT NOT NULL,
   PRIMARY KEY (numero_cuenta),
   INDEX idx_cuentas_cliente_id (cliente_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS movimientos (
   id BIGINT NOT NULL AUTO_INCREMENT,
   numero_cuenta VARCHAR(50) NOT NULL,
   fecha DATETIME(6) NOT NULL,
   tipo_movimiento ENUM('DEPOSITO', 'RETIRO') NOT NULL,
   valor DECIMAL(19,2) NOT NULL,
   saldo_disponible DECIMAL(19,2) NOT NULL,
   descripcion VARCHAR(255) NULL,
   PRIMARY KEY (id),
   INDEX idx_movimientos_cuenta_fecha (numero_cuenta, fecha, id),
   CONSTRAINT fk_movimientos_cuentas
       FOREIGN KEY (numero_cuenta) REFERENCES cuentas (numero_cuenta)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS cliente_outbox (
   revision BIGINT NOT NULL AUTO_INCREMENT,
   evento_id VARCHAR(36) NOT NULL,
   cliente_id BIGINT NOT NULL,
   nombre VARCHAR(255) NOT NULL,
   activo BOOLEAN NOT NULL,
   publicado BOOLEAN NOT NULL DEFAULT FALSE,
   PRIMARY KEY (revision),
   CONSTRAINT uk_cliente_outbox_evento_id UNIQUE (evento_id),
   INDEX idx_cliente_outbox_pendientes (publicado, revision)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;



CREATE TABLE IF NOT EXISTS cliente_proyeccion (
   cliente_id BIGINT NOT NULL,
   nombre VARCHAR(255) NOT NULL,
   activo BOOLEAN NOT NULL,
   revision BIGINT NOT NULL,
   PRIMARY KEY (cliente_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Ejecutar como un solo script y detiene al primer error.
START TRANSACTION;

INSERT INTO clientes (
   nombre, genero, edad, identificacion, direccion, telefono,
   contrasena_hash, estado
) VALUES (
   'Ana Demo', 'FEMENINO', 32, '990000001', 'Calle Demo 101',
   '3000000001', 'SIN_AUTENTICACION_DATOS_DEMO', TRUE
);
SET @ana_id = LAST_INSERT_ID();

INSERT INTO clientes (
   nombre, genero, edad, identificacion, direccion, telefono,
   contrasena_hash, estado
) VALUES (
   'Luis Demo', 'MASCULINO', 41, '990000002', 'Calle Demo 102',
   '3000000002', 'SIN_AUTENTICACION_DATOS_DEMO', TRUE
);
SET @luis_id = LAST_INSERT_ID();

INSERT INTO clientes (
   nombre, genero, edad, identificacion, direccion, telefono,
   contrasena_hash, estado
) VALUES (
   'Marta Demo', 'FEMENINO', 29, '990000003', 'Calle Demo 103',
   '3000000003', 'SIN_AUTENTICACION_DATOS_DEMO', FALSE
);
SET @marta_id = LAST_INSERT_ID();

-- Los eventos quedan finalizados porque la proyección se carga aquí mismo.
INSERT INTO cliente_outbox (evento_id, cliente_id, nombre, activo, publicado)
SELECT UUID(), c.cliente_id, c.nombre, c.estado, TRUE
FROM clientes c
WHERE c.cliente_id IN (@ana_id, @luis_id, @marta_id);

INSERT INTO cliente_proyeccion (cliente_id, nombre, activo, revision)
SELECT o.cliente_id, o.nombre, o.activo, o.revision
FROM cliente_outbox o
WHERE o.cliente_id IN (@ana_id, @luis_id, @marta_id);



INSERT INTO cuentas (
   numero_cuenta, tipo_cuenta, saldo_inicial, saldo_disponible,
   estado, cliente_id
) VALUES
   ('990001', 'AHORROS', 1000.00, 1050.00, TRUE, @ana_id),
   ('990002', 'AHORROS', 100.00, 100.00, TRUE, @luis_id),
   ('990003', 'CORRIENTE', 500.00, 500.00, FALSE, @luis_id);

INSERT INTO movimientos (
   numero_cuenta, fecha, tipo_movimiento, valor, saldo_disponible, descripcion
) VALUES
   ('990001', '2026-12-01 14:00:00.000000', 'DEPOSITO', 200.00, 1200.00, 'Depósito de prueba'),
   ('990001', '2026-12-02 14:00:00.000000', 'RETIRO', -150.00, 1050.00, 'Retiro de prueba');

COMMIT;
