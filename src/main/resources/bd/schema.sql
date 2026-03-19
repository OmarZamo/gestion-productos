-- ============================================================
-- PRUEBA TÉCNICA: Gestión de Productos y Precios
-- ============================================================

CREATE DATABASE IF NOT EXISTS gestion_productos
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE gestion_productos;

-- ------------------------------------------------------------
-- TABLA: producto
-- ------------------------------------------------------------
CREATE TABLE producto (
    id_producto     INT             NOT NULL AUTO_INCREMENT,
    nombre          VARCHAR(150)    NOT NULL,
    descripcion     TEXT            NULL,
    categoria       VARCHAR(100)    NOT NULL,
    estado          TINYINT(1)      NOT NULL DEFAULT 1, 
    fecha_creacion  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_producto PRIMARY KEY (id_producto)
);

-- ------------------------------------------------------------
-- TABLA: precio
-- ------------------------------------------------------------
CREATE TABLE precio (
    id_precio               INT             NOT NULL AUTO_INCREMENT,
    id_producto             INT             NOT NULL,
    monto                   DECIMAL(12, 2)  NOT NULL,
    fecha_inicio_vigencia   DATE            NOT NULL,
    fecha_fin_vigencia      DATE            NULL,      
    fecha_creacion          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_precio    PRIMARY KEY (id_precio),
    CONSTRAINT fk_precio_producto
        FOREIGN KEY (id_producto)
        REFERENCES producto (id_producto)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);


-- ------------------------------------------------------------
-- DATOS DE PRUEBA
-- ------------------------------------------------------------
INSERT INTO producto (nombre, descripcion, categoria, estado) VALUES
('Laptop Dell XPS 15',    'Laptop de alto rendimiento 15"', 'Electrónica',   1),
('Silla Ergonómica',      'Silla de oficina con soporte lumbar', 'Mobiliario', 1),
('Monitor LG 27"',        'Monitor 4K IPS 27 pulgadas',     'Electrónica',   1),
('Teclado Mecánico',      'Teclado Cherry MX Red',          'Periféricos',   1),
('Auriculares Sony WH',   'Auriculares inalámbricos ANC',   'Periféricos',   0);

INSERT INTO precio (id_producto, monto, fecha_inicio_vigencia, fecha_fin_vigencia) VALUES
-- Laptop: precio antiguo ya vencido + precio vigente actual
(1, 28000.00, '2024-01-01', '2024-12-31'),
(1, 31500.00, '2025-01-01', NULL),
-- Silla: un solo precio vigente
(2,  4500.00, '2024-06-01', NULL),
-- Monitor: precio vigente
(3, 12000.00, '2025-01-01', NULL),
-- Teclado: precio vigente
(4,  1800.00, '2024-09-01', NULL),
-- Auriculares: precio vigente
(5,  5200.00, '2025-03-01', NULL);