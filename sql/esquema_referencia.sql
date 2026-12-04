-- ============================================================================
-- Sistema de Inventarios ACIEL · Módulo JDBC
-- Esquema de referencia de las tablas utilizadas por el módulo.
--
-- Este archivo documenta la estructura real del esquema `sistema_inventarios`
-- creado por las migraciones Laravel del sistema. No está pensado para
-- ejecutarse sobre una base existente: se incluye como evidencia del modelo
-- de datos y de las columnas que utiliza la capa JDBC.
-- ============================================================================

CREATE TABLE tipos_activo (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre      VARCHAR(100)    NOT NULL,
    activo      TINYINT(1)      NOT NULL DEFAULT 1,
    created_at  TIMESTAMP       NULL,
    updated_at  TIMESTAMP       NULL,
    PRIMARY KEY (id),
    UNIQUE KEY tipos_activo_nombre_unique (nombre)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE activos (
    id                      BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    numero_placa            VARCHAR(50)     NOT NULL,
    serial                  VARCHAR(100)    NOT NULL,
    modelo                  VARCHAR(100)    NULL,
    marca                   VARCHAR(100)    NULL,
    id_tipo                 BIGINT UNSIGNED NOT NULL,
    id_empleado_asignado    BIGINT UNSIGNED NULL,
    estado                  VARCHAR(20)     NOT NULL DEFAULT 'Disponible',
    ubicacion_fisica        VARCHAR(200)    NULL,
    fecha_compra            DATE            NULL,
    fecha_fin_garantia      DATE            NULL,
    valor                   DECIMAL(18, 2)  NULL,
    observaciones           VARCHAR(500)    NULL,
    procesador              VARCHAR(200)    NULL,
    memoria_ram             VARCHAR(100)    NULL,
    disco_duro              VARCHAR(200)    NULL,
    sistema_operativo       VARCHAR(100)    NULL,
    mac                     VARCHAR(50)     NULL,
    paquete_office          VARCHAR(100)    NULL,
    antivirus               VARCHAR(100)    NULL,
    activo                  TINYINT(1)      NOT NULL DEFAULT 1,
    created_at              TIMESTAMP       NULL,
    updated_at              TIMESTAMP       NULL,
    PRIMARY KEY (id),
    UNIQUE KEY activos_serial_unique (serial),
    KEY activos_numero_placa_index (numero_placa),
    KEY activos_estado_index (estado),
    KEY activos_fecha_fin_garantia_index (fecha_fin_garantia),
    KEY activos_activo_estado_index (activo, estado),
    KEY activos_activo_id_tipo_index (activo, id_tipo),
    CONSTRAINT activos_id_tipo_foreign
        FOREIGN KEY (id_tipo) REFERENCES tipos_activo (id)
        ON DELETE RESTRICT,
    CONSTRAINT activos_id_empleado_asignado_foreign
        FOREIGN KEY (id_empleado_asignado) REFERENCES empleados (id)
        ON DELETE SET NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
