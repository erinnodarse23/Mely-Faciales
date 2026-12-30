ALTER TABLE servicio_opciones ADD COLUMN IF NOT EXISTS video_url TEXT;

CREATE TABLE IF NOT EXISTS opcion_fotos (
    id UUID NOT NULL PRIMARY KEY,
    opcion_id UUID NOT NULL REFERENCES servicio_opciones(id) ON DELETE CASCADE,
    url TEXT NOT NULL,
    orden INTEGER NOT NULL,
    CONSTRAINT chk_opcion_fotos_orden CHECK (orden >= 0)
);

CREATE INDEX IF NOT EXISTS idx_opcion_fotos_opcion ON opcion_fotos(opcion_id, orden);

DELETE FROM servicio_fotos sf
WHERE EXISTS (
    SELECT 1 FROM servicio_opciones so
    WHERE so.servicio_id = sf.servicio_id AND so.activo = TRUE
);

UPDATE servicios s
SET imagen_url = NULL, video_url = NULL
WHERE EXISTS (
    SELECT 1 FROM servicio_opciones so
    WHERE so.servicio_id = s.id AND so.activo = TRUE
);
