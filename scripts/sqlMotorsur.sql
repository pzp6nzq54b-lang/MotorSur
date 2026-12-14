CREATE DATABASE IF NOT EXISTS motorsur;
USE motorsur;

DROP TABLE IF EXISTS camion;
DROP TABLE IF EXISTS moto;
DROP TABLE IF EXISTS auto;
DROP TABLE IF EXISTS vehiculo;
DROP TABLE IF EXISTS tipo_vehiculo;
DROP TABLE IF EXISTS propietario;

-- 1. Catálogo de tipos de vehículo (3FN)
CREATE TABLE tipo_vehiculo (
                               id_tipo INT         NOT NULL AUTO_INCREMENT,
                               nombre  VARCHAR(30) NOT NULL,
                               PRIMARY KEY (id_tipo),
                               CONSTRAINT uq_tipo_vehiculo_nombre UNIQUE (nombre)
);

INSERT INTO tipo_vehiculo (nombre) VALUES
                                       ('Auto'),
                                       ('Moto'),
                                       ('Camión');

-- 2. Propietarios (3FN)
CREATE TABLE propietario (
                             rut             VARCHAR(15)  NOT NULL,
                             nombre_completo VARCHAR(120) NOT NULL,
                             telefono        VARCHAR(20)  NOT NULL,
                             PRIMARY KEY (rut)
);

-- 3. Vehículos base (3FN)
CREATE TABLE vehiculo (
                          patente          VARCHAR(10)  NOT NULL,
                          id_tipo          INT          NOT NULL,
                          marca            VARCHAR(60)  NOT NULL,
                          modelo           VARCHAR(60)  NOT NULL,
                          anio_fabricacion INT          NOT NULL,
                          kilometraje      INT          NOT NULL,
                          estado           VARCHAR(30)  NOT NULL,
                          propietario_rut  VARCHAR(15)  NOT NULL,
                          PRIMARY KEY (patente),
                          CONSTRAINT fk_vehiculo_tipo FOREIGN KEY (id_tipo)
                              REFERENCES tipo_vehiculo (id_tipo),
                          CONSTRAINT fk_vehiculo_propietario FOREIGN KEY (propietario_rut)
                              REFERENCES propietario (rut),
                          CONSTRAINT chk_vehiculo_anio CHECK (anio_fabricacion BETWEEN 1980 AND 2026),
                          CONSTRAINT chk_vehiculo_km CHECK (kilometraje >= 0)
);

-- 4. Subtabla Auto
CREATE TABLE auto (
                      patente          VARCHAR(10) NOT NULL,
                      cantidad_puertas INT         NOT NULL,
                      combustible      VARCHAR(20) NOT NULL,
                      PRIMARY KEY (patente),
                      CONSTRAINT fk_auto_vehiculo FOREIGN KEY (patente)
                          REFERENCES vehiculo (patente) ON DELETE CASCADE,
                      CONSTRAINT chk_auto_puertas CHECK (cantidad_puertas BETWEEN 2 AND 5),
                      CONSTRAINT chk_auto_combustible CHECK (combustible IN ('Bencina', 'Diésel', 'Eléctrico'))
);

-- 5. Subtabla Moto
CREATE TABLE moto (
                      patente    VARCHAR(10) NOT NULL,
                      cilindrada INT         NOT NULL,
                      tipo_uso   VARCHAR(20) NOT NULL,
                      PRIMARY KEY (patente),
                      CONSTRAINT fk_moto_vehiculo FOREIGN KEY (patente)
                          REFERENCES vehiculo (patente) ON DELETE CASCADE,
                      CONSTRAINT chk_moto_cilindrada CHECK (cilindrada BETWEEN 50 AND 2000),
                      CONSTRAINT chk_moto_uso CHECK (tipo_uso IN ('Urbana', 'Deportiva', 'Todoterreno'))
);

-- 6. Subtabla Camión
CREATE TABLE camion (
                        patente         VARCHAR(10)  NOT NULL,
                        capacidad_carga DECIMAL(6,2) NOT NULL,
                        cantidad_ejes   INT          NOT NULL,
                        PRIMARY KEY (patente),
                        CONSTRAINT fk_camion_vehiculo FOREIGN KEY (patente)
                            REFERENCES vehiculo (patente) ON DELETE CASCADE,
                        CONSTRAINT chk_camion_carga CHECK (capacidad_carga > 0 AND capacidad_carga <= 45),
                        CONSTRAINT chk_camion_ejes CHECK (cantidad_ejes BETWEEN 2 AND 9)
);