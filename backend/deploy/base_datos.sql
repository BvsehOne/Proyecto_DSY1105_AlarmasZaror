-- =====================================================================
--  Base de datos Alarmas Zaror (MySQL 8 en AWS RDS)
--  Spring Boot crea las tablas solo (ddl-auto=update). Este script sirve
--  como referencia y para crear el usuario de SOLO LECTURA del profesor.
--  Ejecutar conectado como admin:
--     mysql -h ENDPOINT_RDS -u admin -p < base_datos.sql
-- =====================================================================
CREATE DATABASE IF NOT EXISTS zaror CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE zaror;

CREATE TABLE IF NOT EXISTS alertas (
  id             BIGINT AUTO_INCREMENT PRIMARY KEY,
  id_local       BIGINT,
  tipo           VARCHAR(60)  NOT NULL,
  fecha_hora     VARCHAR(40),
  ubicacion      VARCHAR(300) NOT NULL,
  descripcion    VARCHAR(500) NOT NULL,
  estado         VARCHAR(20)  NOT NULL,
  latitud        DOUBLE,
  longitud       DOUBLE,
  dispositivo    VARCHAR(120),
  foto_base64    LONGTEXT,
  creado_en      DATETIME(6),
  actualizado_en DATETIME(6)
);

CREATE TABLE IF NOT EXISTS eventos (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  tipo        VARCHAR(60) NOT NULL,
  dispositivo VARCHAR(120),
  datos_json  LONGTEXT,
  recibido_en DATETIME(6)
);

-- Usuario para el profesor: puede conectarse desde cualquier IP ('%') y solo LEER.
CREATE USER IF NOT EXISTS 'profesor'@'%' IDENTIFIED BY 'Profe2026!';
GRANT SELECT ON zaror.* TO 'profesor'@'%';
FLUSH PRIVILEGES;

-- Consultas útiles para mostrar en la defensa
-- SELECT id, tipo, ubicacion, estado, dispositivo, creado_en FROM alertas ORDER BY id DESC;
-- SELECT id, tipo, dispositivo, datos_json, recibido_en FROM eventos ORDER BY id DESC LIMIT 20;
-- SELECT estado, COUNT(*) FROM alertas GROUP BY estado;
