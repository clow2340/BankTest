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

-- Datos de ejemplo para desarrollo local
START TRANSACTION;

SET @identificacion_demo = 'DEMO-CLIENTE-001';
SET @cuenta_demo = 'DEMO-CTA-001';
SET @evento_demo = '59bc468a-d69c-4e05-b9ae-4cfe24c23401';

INSERT INTO clientes (
    nombre, genero, edad, identificacion, direccion,
    telefono, contrasena_hash, estado
)
SELECT
    'Ana Torres', 'Femenino', 32, @identificacion_demo, 'Calle Demo 10',
    '3000000001',
    '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQMGsLjxVUgjOMHsEo9/4sIeqkT2',
    TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM clientes WHERE identificacion = @identificacion_demo
);

SET @cliente_demo_id = (
    SELECT cliente_id FROM clientes
    WHERE identificacion = @identificacion_demo
);

