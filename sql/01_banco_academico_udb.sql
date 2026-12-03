-- =====================================================================
--  Banco Académico UDB - Fase 2
--  Script de base de datos MySQL 8 (clientes, cuentas y transacciones)
--
--  Ejecutar completo en MySQL Workbench (rayo ⚡) o con:
--     mysql -u root -p < banco_academico_udb.sql
--  OJO: borra y vuelve a crear la base banco_academico_udb.
-- =====================================================================

DROP DATABASE IF EXISTS banco_academico_udb;
CREATE DATABASE banco_academico_udb
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE banco_academico_udb;

-- ---------------------------------------------------------------------
-- Tabla: cliente
-- ---------------------------------------------------------------------
CREATE TABLE cliente (
    id_cliente      INT AUTO_INCREMENT PRIMARY KEY,
    codigo_cliente  VARCHAR(10)  NOT NULL UNIQUE,
    dui             CHAR(10)     NOT NULL UNIQUE,
    nombres         VARCHAR(60)  NOT NULL,
    apellidos       VARCHAR(60)  NOT NULL,
    telefono        VARCHAR(9)   NULL,
    correo          VARCHAR(100) NULL,
    direccion       VARCHAR(200) NULL,
    estado          ENUM('Activo', 'Inactivo', 'Bloqueado') NOT NULL DEFAULT 'Activo',
    fecha_registro  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_cliente_codigo CHECK (codigo_cliente REGEXP '^CLI-[0-9]{4}$'),
    CONSTRAINT chk_cliente_dui    CHECK (dui REGEXP '^[0-9]{8}-[0-9]$')
);

-- ---------------------------------------------------------------------
-- Tabla: cuenta
-- El saldo nunca puede ser negativo (CHECK) y solo cambia mediante
-- transacciones registradas en la tabla transaccion.
-- ---------------------------------------------------------------------
CREATE TABLE cuenta (
    id_cuenta      INT AUTO_INCREMENT PRIMARY KEY,
    numero_cuenta  VARCHAR(20)   NOT NULL UNIQUE,
    id_cliente     INT           NOT NULL,
    tipo_cuenta    ENUM('Ahorro', 'Corriente') NOT NULL,
    saldo          DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    estado         ENUM('Activa', 'Bloqueada', 'Cerrada') NOT NULL DEFAULT 'Activa',
    fecha_apertura DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_cuenta_saldo  CHECK (saldo >= 0),
    CONSTRAINT fk_cuenta_cliente FOREIGN KEY (id_cliente)
        REFERENCES cliente (id_cliente)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
);

-- ---------------------------------------------------------------------
-- Tabla: transaccion  (NUEVA EN FASE 2)
-- Una fila por cada movimiento de dinero. Una transferencia genera DOS
-- filas (enviada en la cuenta origen y recibida en la cuenta destino)
-- unidas por la misma referencia (TRF-000001).
-- ---------------------------------------------------------------------
CREATE TABLE transaccion (
    id_transaccion        INT AUTO_INCREMENT PRIMARY KEY,
    id_cuenta             INT           NOT NULL,
    tipo                  ENUM('Apertura', 'Deposito', 'Retiro',
                               'Transferencia enviada', 'Transferencia recibida') NOT NULL,
    monto                 DECIMAL(12,2) NOT NULL,
    saldo_resultante      DECIMAL(12,2) NOT NULL,
    descripcion           VARCHAR(150)  NULL,
    id_cuenta_relacionada INT           NULL,
    referencia            VARCHAR(20)   NULL,
    fecha                 DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_transaccion_monto CHECK (monto > 0),
    CONSTRAINT chk_transaccion_saldo CHECK (saldo_resultante >= 0),
    CONSTRAINT fk_transaccion_cuenta FOREIGN KEY (id_cuenta)
        REFERENCES cuenta (id_cuenta)
        ON DELETE RESTRICT,
    CONSTRAINT fk_transaccion_relacionada FOREIGN KEY (id_cuenta_relacionada)
        REFERENCES cuenta (id_cuenta)
        ON DELETE RESTRICT
);

CREATE INDEX idx_transaccion_cuenta_fecha ON transaccion (id_cuenta, fecha);
CREATE INDEX idx_transaccion_tipo_fecha   ON transaccion (tipo, fecha);

-- ---------------------------------------------------------------------
-- Vistas de apoyo para los reportes
-- ---------------------------------------------------------------------
CREATE VIEW vw_cuentas AS
SELECT cu.numero_cuenta,
       CONCAT(cl.nombres, ' ', cl.apellidos) AS titular,
       cl.dui,
       cu.tipo_cuenta,
       cu.saldo,
       cu.estado,
       cu.fecha_apertura
FROM cuenta cu
JOIN cliente cl ON cl.id_cliente = cu.id_cliente;

CREATE VIEW vw_historial_transacciones AS
SELECT t.id_transaccion,
       t.fecha,
       cu.numero_cuenta,
       CONCAT(cl.nombres, ' ', cl.apellidos) AS titular,
       t.tipo,
       t.monto,
       t.saldo_resultante,
       t.descripcion,
       rel.numero_cuenta AS cuenta_relacionada,
       t.referencia
FROM transaccion t
JOIN cuenta cu       ON cu.id_cuenta  = t.id_cuenta
JOIN cliente cl      ON cl.id_cliente = cu.id_cliente
LEFT JOIN cuenta rel ON rel.id_cuenta = t.id_cuenta_relacionada;

-- =====================================================================
-- Datos de prueba (los saldos cuadran con las transacciones)
-- =====================================================================
INSERT INTO cliente (id_cliente, codigo_cliente, dui, nombres, apellidos, telefono, correo, direccion, estado, fecha_registro) VALUES
(1, 'CLI-0001', '04567812-3', 'Ana Sofía',      'Martínez López',  '7012-3456', 'ana.martinez@correo.com',    'San Salvador',            'Activo',    '2026-11-02 08:15:00'),
(2, 'CLI-0002', '05123478-9', 'Carlos Ernesto', 'Hernández Ruiz',  '7788-1122', 'carlos.hernandez@correo.com', 'Soyapango, San Salvador', 'Activo',    '2026-11-02 09:00:00'),
(3, 'CLI-0003', '03987654-1', 'María José',     'Rivas Castillo',  '6123-4567', NULL,                          'Santa Tecla, La Libertad','Bloqueado', '2026-11-03 10:30:00'),
(4, 'CLI-0004', '02345678-9', 'Luis Fernando',  'Pérez Molina',    '7555-9090', 'luis.perez@correo.com',       'Antiguo Cuscatlán',       'Activo',    '2026-11-04 14:20:00'),
(5, 'CLI-0005', '01234567-8', 'Gabriela',       'Flores Méndez',   '7333-4455', 'gabriela.flores@correo.com',  'Mejicanos',               'Inactivo',  '2026-11-05 11:45:00');

INSERT INTO cuenta (id_cuenta, numero_cuenta, id_cliente, tipo_cuenta, saldo, estado, fecha_apertura) VALUES
(1, 'AH-2026-000001', 1, 'Ahorro',    295.25, 'Activa',    '2026-11-02 08:20:00'),
(2, 'CC-2026-000002', 1, 'Corriente', 430.00, 'Activa',    '2026-11-02 08:25:00'),
(3, 'AH-2026-000003', 2, 'Ahorro',    200.00, 'Activa',    '2026-11-02 09:05:00'),
(4, 'AH-2026-000004', 3, 'Ahorro',     25.00, 'Bloqueada', '2026-11-03 10:35:00'),
(5, 'AH-2026-000005', 4, 'Ahorro',    150.00, 'Activa',    '2026-11-04 14:25:00');

INSERT INTO transaccion (id_cuenta, tipo, monto, saldo_resultante, descripcion, id_cuenta_relacionada, referencia, fecha) VALUES
-- AH-2026-000001 (Ana): 150.00 + 320.50 - 75.25 - 100.00 = 295.25
(1, 'Apertura',               150.00, 150.00, 'Depósito de apertura',      NULL, NULL,         '2026-11-02 08:20:00'),
(1, 'Deposito',               320.50, 470.50, 'Depósito de salario',       NULL, NULL,         '2026-11-06 09:10:00'),
(1, 'Retiro',                  75.25, 395.25, 'Retiro en cajero',          NULL, NULL,         '2026-11-07 17:40:00'),
-- CC-2026-000002 (Ana): 500.00 - 120.00 + 50.00 = 430.00
(2, 'Apertura',               500.00, 500.00, 'Depósito de apertura',      NULL, NULL,         '2026-11-02 08:25:00'),
(2, 'Retiro',                 120.00, 380.00, 'Pago de proveedor',         NULL, NULL,         '2026-11-08 10:00:00'),
-- AH-2026-000003 (Carlos): 40.00 + 60.00 + 100.00 = 200.00
(3, 'Apertura',                40.00,  40.00, 'Depósito de apertura',      NULL, NULL,         '2026-11-02 09:05:00'),
(3, 'Deposito',                60.00, 100.00, 'Depósito en ventanilla',    NULL, NULL,         '2026-11-09 08:30:00'),
-- AH-2026-000004 (María, bloqueada): 25.00
(4, 'Apertura',                25.00,  25.00, 'Depósito de apertura',      NULL, NULL,         '2026-11-03 10:35:00'),
-- AH-2026-000005 (Luis): 200.00 - 50.00 = 150.00
(5, 'Apertura',               200.00, 200.00, 'Depósito de apertura',      NULL, NULL,         '2026-11-04 14:25:00'),
-- Transferencia TRF-000001: Ana (AH-...01) -> Carlos (AH-...03) $100.00
(1, 'Transferencia enviada',  100.00, 295.25, 'Pago de préstamo',          3,    'TRF-000001', '2026-11-10 12:00:00'),
(3, 'Transferencia recibida', 100.00, 200.00, 'Pago de préstamo',          1,    'TRF-000001', '2026-11-10 12:00:00'),
-- Transferencia TRF-000002: Luis (AH-...05) -> Ana corriente (CC-...02) $50.00
(5, 'Transferencia enviada',   50.00, 150.00, 'Abono a cuenta',            2,    'TRF-000002', '2026-11-11 15:30:00'),
(2, 'Transferencia recibida',  50.00, 430.00, 'Abono a cuenta',            5,    'TRF-000002', '2026-11-11 15:30:00');

-- Comprobación rápida: el saldo de cada cuenta debe ser igual al último saldo_resultante
-- SELECT c.numero_cuenta, c.saldo,
--        (SELECT t.saldo_resultante FROM transaccion t WHERE t.id_cuenta = c.id_cuenta
--         ORDER BY t.fecha DESC, t.id_transaccion DESC LIMIT 1) AS ultimo
-- FROM cuenta c;
