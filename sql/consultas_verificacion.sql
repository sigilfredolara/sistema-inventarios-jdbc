-- ============================================================================
-- Consultas de verificación del módulo JDBC.
-- Ejecutar sobre la base de datos `sistema_inventarios`.
-- ============================================================================

-- 1. Tipos de activo disponibles para el registro.
SELECT id, nombre, activo
FROM tipos_activo
WHERE activo = 1
ORDER BY nombre;

-- 2. Conteo de activos registrados.
SELECT COUNT(*) AS total_activos
FROM activos;

-- 3. Activos con el nombre de su tipo.
SELECT a.id,
       a.numero_placa,
       a.serial,
       t.nombre AS tipo,
       a.estado,
       a.valor
FROM activos a
INNER JOIN tipos_activo t ON t.id = a.id_tipo
ORDER BY a.id;

-- 4. Activos en mantenimiento (filtro utilizado por la prueba CRUD).
SELECT a.id, a.numero_placa, a.serial, a.estado
FROM activos a
WHERE a.estado = 'Mantenimiento'
ORDER BY a.id;

-- 5. Comprobación de que el registro de prueba fue eliminado.
SELECT COUNT(*) AS registros_de_prueba
FROM activos
WHERE serial = 'JDBC-SN-0001';
