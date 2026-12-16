CREATE DATABASE IF NOT EXISTS cafe_express CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cafe_express;

CREATE TABLE cliente (
    rut VARCHAR(15) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    puntos INT DEFAULT 0
);

CREATE TABLE pedido (
    codigo_pedido VARCHAR(30) PRIMARY KEY,
    rut_cliente VARCHAR(15) NOT NULL,
    fecha VARCHAR(30) NOT NULL,
    tipo_pedido VARCHAR(20) NOT NULL,
    precio_base INT NOT NULL,
    estado VARCHAR(30) NOT NULL,
    tamano VARCHAR(20) NULL,
    temperatura VARCHAR(20) NULL,
    calentar TINYINT(1) NULL,
    unidades INT NULL,
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
        ON DELETE CASCADE ON UPDATE CASCADE
);

INSERT INTO cliente (rut, nombre, telefono, puntos) VALUES
('11111111-1', 'Camila Soto', '987654321', 50),
('22222222-2', 'Diego Muñoz', '912345678', 10);