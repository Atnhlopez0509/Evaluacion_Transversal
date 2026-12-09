-- =====================================================================
-- Crea la base de datos consolafix, sus tablas y catálogos iniciales.
-- Ejecuta el script completo. Al ejecutarlo se reemplaza la base existente.
-- =====================================================================

DROP DATABASE IF EXISTS consolafix;
CREATE DATABASE consolafix CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE consolafix;

-- Catálogo de tipos de dispositivo
CREATE TABLE tipo_dispositivo (
    codigo       VARCHAR(20)  NOT NULL,
    descripcion  VARCHAR(40)  NOT NULL,
    CONSTRAINT pk_tipo_dispositivo PRIMARY KEY (codigo),
    CONSTRAINT uq_tipo_dispositivo_descripcion UNIQUE (descripcion)
) ENGINE=InnoDB;

-- Catálogo de estados de una orden
CREATE TABLE estado_orden (
    codigo       VARCHAR(30)  NOT NULL,
    descripcion  VARCHAR(40)  NOT NULL,
    orden        TINYINT      NOT NULL,
    CONSTRAINT pk_estado_orden PRIMARY KEY (codigo),
    CONSTRAINT uq_estado_orden_descripcion UNIQUE (descripcion),
    CONSTRAINT uq_estado_orden_orden UNIQUE (orden)
) ENGINE=InnoDB;

-- Clientes que ingresan equipos al taller
CREATE TABLE clientes (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    rut              VARCHAR(12)     NOT NULL,
    nombre_completo  VARCHAR(120)    NOT NULL,
    correo           VARCHAR(254)    NULL,
    telefono         VARCHAR(20)     NULL,
    CONSTRAINT pk_clientes PRIMARY KEY (id),
    CONSTRAINT uq_clientes_rut UNIQUE (rut)
) ENGINE=InnoDB;

-- Dispositivos registrados.
-- Los campos de subtipo se usan según el tipo de dispositivo:
-- sobremesa: almacenamiento, edición y lector;
-- portátil: pantalla, batería y controles desmontables;
-- control: conexión, drift y retroalimentación háptica.
CREATE TABLE dispositivos (
    id                       BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    csi                      VARCHAR(30)     NOT NULL,
    tipo                     VARCHAR(20)     NOT NULL,
    marca                    VARCHAR(60)     NOT NULL,
    modelo                   VARCHAR(120)    NOT NULL,
    anio_lanzamiento         SMALLINT UNSIGNED NOT NULL,
    almacenamiento_gb        SMALLINT UNSIGNED NULL,
    edicion                  VARCHAR(30)     NULL,
    lector_discos            BOOLEAN         NULL,
    pantalla_pulgadas        DECIMAL(4,1)    NULL,
    estado_bateria           ENUM('OPTIMA', 'DEGRADADA', 'HINCHADA') NULL,
    controles_desmontables   BOOLEAN         NULL,
    tipo_conexion            ENUM('ALAMBRICO', 'INALAMBRICO') NULL,
    falla_drift              BOOLEAN         NULL,
    haptica_avanzada         BOOLEAN         NULL,
    CONSTRAINT pk_dispositivos PRIMARY KEY (id),
    CONSTRAINT uq_dispositivos_csi UNIQUE (csi),
    CONSTRAINT ck_dispositivos_csi_formato CHECK (csi REGEXP '^[A-Z]{2}[0-9]{4}$'),
    CONSTRAINT ck_dispositivos_csi_tipo CHECK (
        (tipo = 'SOBREMESA' AND csi REGEXP '^CS[0-9]{4}$') OR
        (tipo = 'PORTATIL' AND csi REGEXP '^CP[0-9]{4}$') OR
        (tipo = 'CONTROL' AND csi REGEXP '^CT[0-9]{4}$')
    ),
    CONSTRAINT fk_dispositivos_tipo FOREIGN KEY (tipo) REFERENCES tipo_dispositivo (codigo),
    CONSTRAINT ck_dispositivos_anio CHECK (anio_lanzamiento BETWEEN 1985 AND 2026),
    CONSTRAINT ck_dispositivos_pantalla CHECK (pantalla_pulgadas IS NULL OR pantalla_pulgadas > 0)
) ENGINE=InnoDB;

-- Órdenes de reparación asociadas a un cliente y un dispositivo
CREATE TABLE ordenes_reparacion (
    id                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    dispositivo_id    BIGINT UNSIGNED NOT NULL,
    cliente_id        BIGINT UNSIGNED NOT NULL,
    falla_reportada   VARCHAR(500)    NOT NULL,
    estado            VARCHAR(30)     NOT NULL DEFAULT 'RECIBIDA',
    costo_estimado    DECIMAL(10,2)   NULL,
    fecha_ingreso     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_ordenes_reparacion PRIMARY KEY (id),
    CONSTRAINT fk_ordenes_dispositivo FOREIGN KEY (dispositivo_id) REFERENCES dispositivos (id),
    CONSTRAINT fk_ordenes_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id),
    CONSTRAINT fk_ordenes_estado FOREIGN KEY (estado) REFERENCES estado_orden (codigo),
    CONSTRAINT ck_ordenes_costo CHECK (costo_estimado IS NULL OR costo_estimado >= 0),
    INDEX ix_ordenes_cliente (cliente_id),
    INDEX ix_ordenes_estado (estado)
) ENGINE=InnoDB;

-- Datos iniciales de catálogos
INSERT INTO tipo_dispositivo (codigo, descripcion) VALUES
    ('SOBREMESA', 'Consola de sobremesa'),
    ('PORTATIL',  'Consola portátil'),
    ('CONTROL',   'Control / mando');

INSERT INTO estado_orden (codigo, descripcion, orden) VALUES
    ('RECIBIDA',          'Recibida',          1),
    ('EN_DIAGNOSTICO',    'En diagnóstico',    2),
    ('EN_REPARACION',     'En reparación',     3),
    ('LISTA_PARA_RETIRO', 'Lista para retiro', 4);