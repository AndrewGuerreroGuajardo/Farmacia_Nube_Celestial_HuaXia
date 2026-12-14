CREATE DATABASE IF NOT EXISTS farmacia_db
    CHARACTER SET utf8mb4;

USE farmacia_db;

CREATE TABLE IF NOT EXISTS producto (
    codigo VARCHAR(9) PRIMARY KEY,
    tipo VARCHAR(20) NOT NULL,
    nombre VARCHAR(40) NOT NULL,
    pureza DECIMAL(5,2) NOT NULL,
    precio_base DECIMAL(12,2) NOT NULL,
    stock INT NOT NULL,
    fecha_caducidad DATE NOT NULL,

    elemento VARCHAR(20),
    edad INT,

    grado INT,
    reino_minimo VARCHAR(60),

    tipo_tesoro VARCHAR(20),
    bestia_origen VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS cultivador (
    jade CHAR(9) PRIMARY KEY,
    nombre_completo VARCHAR(60) NOT NULL,
    reino VARCHAR(60) NOT NULL,
    secta VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS encargo (
    codigo CHAR(8) PRIMARY KEY,
    codigo_producto VARCHAR(9) NOT NULL,
    jade_cultivador CHAR(9) NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(14,4) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Encargado',

    FOREIGN KEY (codigo_producto) REFERENCES producto(codigo),
    FOREIGN KEY (jade_cultivador) REFERENCES cultivador(jade)
);

SHOW TABLES;
