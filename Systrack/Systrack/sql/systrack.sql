-- Ejecutar en MySQL Workbench o phpMyAdmin
CREATE DATABASE IF NOT EXISTS systrack CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE systrack;

CREATE TABLE IF NOT EXISTS coleccion (
    id_coleccion INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(100) NOT NULL,
    descripcion  VARCHAR(255) NOT NULL,
    categoria    VARCHAR(20)  NOT NULL
);

-- una sola tabla para los dos tipos de cancion (columna tipo)
CREATE TABLE IF NOT EXISTS cancion (
    codigo        INT PRIMARY KEY,
    titulo        VARCHAR(150) NOT NULL,
    anio          INT NOT NULL,
    duracion      INT NOT NULL,
    puntuacion    INT NOT NULL,
    favorito      VARCHAR(2)  NOT NULL,
    estado        VARCHAR(20) NOT NULL,
    tipo          VARCHAR(20) NOT NULL,
    bpm           INT NULL,
    plataforma    VARCHAR(20) NULL,
    creador       VARCHAR(100) NULL,
    tipo_version  VARCHAR(20) NULL,
    id_coleccion  INT NOT NULL,
    CONSTRAINT fk_cancion_coleccion FOREIGN KEY (id_coleccion)
        REFERENCES coleccion (id_coleccion)
);

-- datos ficticios de prueba
INSERT INTO coleccion (nombre, descripcion, categoria) VALUES
('Mis favoritas', 'Canciones que escucho siempre', 'Favoritas'),
('Electro nocturno', 'Temas para escuchar de noche', 'Electrónica');

INSERT INTO cancion VALUES
(1, 'Estrella Digital', 2012, 215, 5, 'Sí', 'Registrada', 'Original', 128, 'YouTube', NULL, NULL, 1),
(2, 'Melodía Turquesa', 2015, 180, 4, 'No', 'Destacada', 'Cover/Remix', NULL, NULL, 'Usuario Prueba', 'Remix', 2);
