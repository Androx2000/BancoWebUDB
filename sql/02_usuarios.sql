-- =====================================================================
--  Banco Académico UDB - Fase 3 (web)
--  Usuarios del sistema web y sus roles.
--
--  Ejecutar DESPUÉS de 01_banco_academico_udb.sql (necesita la tabla cliente).
--  Se puede volver a ejecutar: borra y vuelve a crear solo la tabla usuario.
--
--  Usuarios de prueba (usuario / clave):
--     admin     / Admin123    Administrador
--     cajero    / Cajero123   Cajero
--     ana       / Cliente123  Cliente CLI-0001 (activo)
--     maria     / Cliente123  Cliente CLI-0003 (bloqueado: no puede entrar)
--  Las claves se guardan como hash PBKDF2 (ver sv.udb.banco.seguridad.Claves).
--  Para crear otro hash:  java -cp target/classes sv.udb.banco.seguridad.Claves MiClave
-- =====================================================================

USE banco_academico_udb;

DROP TABLE IF EXISTS usuario;

CREATE TABLE usuario (
    id_usuario     INT AUTO_INCREMENT PRIMARY KEY,
    usuario        VARCHAR(30)  NOT NULL UNIQUE,
    clave_hash     VARCHAR(200) NOT NULL,
    nombre         VARCHAR(120) NOT NULL,
    rol            ENUM('Administrador', 'Cajero', 'Cliente') NOT NULL,
    -- Solo los usuarios con rol Cliente apuntan a su cliente del banco (uno a uno).
    id_cliente     INT          NULL UNIQUE,
    activo         BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Rol Cliente <=> tiene id_cliente. Un cajero o admin no puede quedar ligado a un cliente.
    CONSTRAINT chk_usuario_cliente CHECK ((rol = 'Cliente') = (id_cliente IS NOT NULL)),
    -- RESTRICT (y no CASCADE) porque MySQL no permite CHECK sobre columnas con acciones en cascada.
    CONSTRAINT fk_usuario_cliente FOREIGN KEY (id_cliente)
        REFERENCES cliente (id_cliente)
        ON DELETE RESTRICT
        ON UPDATE RESTRICT
);

INSERT INTO usuario (usuario, clave_hash, nombre, rol, id_cliente) VALUES
('admin',  'pbkdf2$210000$qy86ZONNXojY58r4zk7YlA==$Jul+oeDwUvSN0cfSH/xkHR3Pv5eU3awQ27fa3+2DiOk=', 'Administrador del sistema', 'Administrador', NULL),
('cajero', 'pbkdf2$210000$pBSRv9Pd0c10LzYxTqWPjg==$QRGfhLGoYdAq1OL3I+bfpga2wEpGBXbceTha9KklB0E=', 'Cajero de agencia',         'Cajero',        NULL),
('ana',    'pbkdf2$210000$olDyk3gMZE8pKxVMZ5ATuA==$PNLxmyCVr94ehky8kIkd5aY/8efNynB7iauU86/y03w=', 'Ana Sofía Martínez López',  'Cliente',
    (SELECT id_cliente FROM cliente WHERE codigo_cliente = 'CLI-0001')),
('maria',  'pbkdf2$210000$5WeBiEDIczPNbKJtUo/H4g==$kxxBk5lI/VlwEzA8q4g1X6KztSW9ENmAgiUe7GJZWyM=', 'María José Rivas Castillo', 'Cliente',
    (SELECT id_cliente FROM cliente WHERE codigo_cliente = 'CLI-0003'));
