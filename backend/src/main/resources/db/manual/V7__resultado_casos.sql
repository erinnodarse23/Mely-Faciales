CREATE TABLE IF NOT EXISTS resultado_casos (
    id UUID NOT NULL PRIMARY KEY,
    titulo VARCHAR(120),
    comentario_antes TEXT NOT NULL,
    foto_antes_url TEXT NOT NULL,
    orden INTEGER NOT NULL DEFAULT 0,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_resultado_casos_orden CHECK (orden >= 0),
    CONSTRAINT chk_resultado_casos_obligatorios CHECK (btrim(comentario_antes) <> '' AND btrim(foto_antes_url) <> '')
);

CREATE TABLE IF NOT EXISTS resultado_sesiones (
    id UUID NOT NULL PRIMARY KEY,
    caso_id UUID NOT NULL REFERENCES resultado_casos(id) ON DELETE CASCADE,
    descripcion TEXT NOT NULL,
    foto_url TEXT NOT NULL,
    orden INTEGER NOT NULL,
    CONSTRAINT chk_resultado_sesiones_orden CHECK (orden >= 0),
    CONSTRAINT chk_resultado_sesiones_obligatorios CHECK (btrim(descripcion) <> '' AND btrim(foto_url) <> '')
);

CREATE INDEX IF NOT EXISTS idx_resultado_casos_activo_orden ON resultado_casos(activo, orden);

CREATE INDEX IF NOT EXISTS idx_resultado_sesiones_caso_orden ON resultado_sesiones(caso_id, orden);
