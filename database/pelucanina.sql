DROP DATABASE IF EXISTS pelucanina;
CREATE DATABASE pelucanina CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE pelucanina;

CREATE TABLE duenio (
    id_duenio       INT AUTO_INCREMENT PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono        CHAR(9)      NOT NULL,
    comuna          VARCHAR(50)  NOT NULL
);

CREATE TABLE perro (
    codigo_ficha CHAR(8)      PRIMARY KEY,
    nombre       VARCHAR(50)  NOT NULL,
    raza         VARCHAR(50)  NOT NULL,
    edad         INT          NOT NULL,
    peso         DECIMAL(5,2) NOT NULL,
    estado       VARCHAR(15)  NOT NULL DEFAULT 'Agendado',
    id_duenio    INT          NOT NULL,
    CONSTRAINT fk_perro_duenio FOREIGN KEY (id_duenio) REFERENCES duenio(id_duenio)
);

CREATE TABLE perro_pelo_corto (
    codigo_ficha CHAR(8) PRIMARY KEY,
    nivel_muda   INT     NOT NULL,
    antipulgas   BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_corto FOREIGN KEY (codigo_ficha) REFERENCES perro(codigo_ficha)
);

CREATE TABLE perro_pelo_largo (
    codigo_ficha CHAR(8) PRIMARY KEY,
    largo_pelo   INT     NOT NULL,
    nudos        BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_largo FOREIGN KEY (codigo_ficha) REFERENCES perro(codigo_ficha)
);

CREATE TABLE perro_pelo_rizado (
    codigo_ficha  CHAR(8)     PRIMARY KEY,
    densidad_pelo INT         NOT NULL,
    estilo_corte  VARCHAR(10) NOT NULL,
    CONSTRAINT fk_rizado FOREIGN KEY (codigo_ficha) REFERENCES perro(codigo_ficha)
);
