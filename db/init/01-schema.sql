-- 01-schema.sql
-- Script de inicialización para PostgreSQL + PostGIS.
-- Se ejecuta automáticamente al levantar el contenedor `db` del docker-compose
-- (montado en /docker-entrypoint-initdb.d/).

-- 1. Extensión espacial
CREATE EXTENSION IF NOT EXISTS postgis;

-- 2. Tabla de áreas informativas (solo polígonos)
CREATE TABLE IF NOT EXISTS areas_informativas (
    id           BIGSERIAL PRIMARY KEY,
    titulo       VARCHAR(150) NOT NULL,
    descripcion  TEXT,
    geom         GEOMETRY(Polygon, 4326) NOT NULL,
    creado_en    TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 3. Índice espacial para optimizar consultas geográficas futuras
CREATE INDEX IF NOT EXISTS idx_areas_geom ON areas_informativas USING GIST(geom);

-- 4. Datos de ejemplo (un polígono en Lima, Perú)
INSERT INTO areas_informativas (titulo, descripcion, geom)
VALUES (
    'Zona restringida - Centro Histórico',
    'Área informativa de prueba en el centro de Lima.',
    ST_GeomFromGeoJSON('{
        "type":"Polygon",
        "coordinates":[[
            [-77.0428,-12.0464],
            [-77.0420,-12.0464],
            [-77.0420,-12.0460],
            [-77.0428,-12.0460],
            [-77.0428,-12.0464]
        ]]
    }')
)
ON CONFLICT DO NOTHING;