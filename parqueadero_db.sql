-- ============================================================
-- SISTEMA DE GESTIÓN DE PARQUEADERO
-- Base de datos para MySQL (XAMPP)
-- ============================================================
-- INSTRUCCIONES:
--   1. Abra phpMyAdmin en http://localhost/phpmyadmin
--   2. Haga clic en "Nueva" o "SQL"
--   3. Copie y pegue todo este script
--   4. Haga clic en "Continuar" o "Ejecutar"
-- ============================================================

CREATE DATABASE IF NOT EXISTS parqueadero
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_spanish_ci;

USE parqueadero;

-- ── TABLA: usuarios ──────────────────────────────────────────
CREATE TABLE IF NOT EXISTS usuarios (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(50)  NOT NULL UNIQUE,
    password  VARCHAR(100) NOT NULL,
    nombre    VARCHAR(100) NOT NULL,
    rol       ENUM('ADMINISTRADOR','CAJERO') NOT NULL DEFAULT 'CAJERO',
    activo    TINYINT(1)   NOT NULL DEFAULT 1,
    creado_en DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── TABLA: tarifas ───────────────────────────────────────────
CREATE TABLE IF NOT EXISTS tarifas (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    tipo_vehiculo  ENUM('CARRO','MOTO','BICICLETA') NOT NULL,
    valor_hora     DECIMAL(10,2) NOT NULL,
    valor_fraccion DECIMAL(5,2)  NOT NULL DEFAULT 15.00,
    activa         TINYINT(1)    NOT NULL DEFAULT 1,
    creado_en      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── TABLA: parqueos ──────────────────────────────────────────
CREATE TABLE IF NOT EXISTS parqueos (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    placa               VARCHAR(10)  NOT NULL,
    tipo_vehiculo       ENUM('CARRO','MOTO','BICICLETA') NOT NULL,
    hora_entrada        DATETIME     NOT NULL,
    hora_salida         DATETIME     NULL,
    valor_cobrado       DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    estado              ENUM('ACTIVO','FINALIZADO','ANULADO') NOT NULL DEFAULT 'ACTIVO',
    zona                VARCHAR(30)  NULL,
    observaciones       TEXT         NULL,
    motivo_anulacion    TEXT         NULL,
    id_usuario_entrada  INT          NOT NULL,
    id_usuario_salida   INT          NULL,
    creado_en           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_parqueo_entrada FOREIGN KEY (id_usuario_entrada) REFERENCES usuarios(id),
    CONSTRAINT fk_parqueo_salida  FOREIGN KEY (id_usuario_salida)  REFERENCES usuarios(id),
    INDEX idx_placa  (placa),
    INDEX idx_estado (estado),
    INDEX idx_fecha  (hora_entrada)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── TABLA: configuracion ─────────────────────────────────────
CREATE TABLE IF NOT EXISTS configuracion (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    clave       VARCHAR(50)  NOT NULL UNIQUE,
    valor       VARCHAR(200) NOT NULL,
    descripcion VARCHAR(255) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- DATOS INICIALES
-- ============================================================

-- Usuarios por defecto
-- Contraseña: admin123  → usuario: admin
-- Contraseña: cajero123 → usuario: cajero
INSERT INTO usuarios (username, password, nombre, rol, activo) VALUES
('admin',  'admin123',  'Administrador del Sistema', 'ADMINISTRADOR', 1),
('cajero', 'cajero123', 'Cajero Principal',           'CAJERO',         1);

-- Tarifas iniciales (en pesos colombianos)
INSERT INTO tarifas (tipo_vehiculo, valor_hora, valor_fraccion, activa) VALUES
('CARRO',     3500.00, 15.00, 1),
('MOTO',      2000.00, 15.00, 1),
('BICICLETA', 1000.00, 15.00, 1);

-- Configuración inicial
INSERT INTO configuracion (clave, valor, descripcion) VALUES
('NOMBRE_PARQUEADERO', 'Parqueadero Central', 'Nombre del parqueadero que aparece en comprobantes'),
('CAPACIDAD_TOTAL',    '50',                  'Número máximo de vehículos permitidos en el parqueadero'),
('MINUTOS_GRACIA',     '15',                  'Minutos iniciales sin costo para el cliente');

-- ============================================================
-- VISTA: vehículos activos con tiempo
-- ============================================================
CREATE OR REPLACE VIEW v_activos AS
    SELECT
        p.id,
        p.placa,
        p.tipo_vehiculo,
        p.hora_entrada,
        TIMESTAMPDIFF(MINUTE, p.hora_entrada, NOW()) AS minutos_transcurridos,
        p.zona,
        u.nombre AS operador_entrada
    FROM parqueos p
    JOIN usuarios u ON p.id_usuario_entrada = u.id
    WHERE p.estado = 'ACTIVO'
    ORDER BY p.hora_entrada DESC;

-- ============================================================
-- VISTA: reporte diario
-- ============================================================
CREATE OR REPLACE VIEW v_reporte_diario AS
    SELECT
        DATE(hora_entrada)        AS fecha,
        tipo_vehiculo,
        COUNT(*)                  AS total_registros,
        SUM(CASE WHEN estado = 'FINALIZADO' THEN 1 ELSE 0 END) AS salidas,
        SUM(valor_cobrado)        AS recaudo_total
    FROM parqueos
    GROUP BY DATE(hora_entrada), tipo_vehiculo
    ORDER BY fecha DESC, tipo_vehiculo;

-- ============================================================
-- FIN DEL SCRIPT
-- Verifique en phpMyAdmin que se crearon:
--   Tablas : usuarios, tarifas, parqueos, configuracion
--   Vistas : v_activos, v_reporte_diario
-- ============================================================
