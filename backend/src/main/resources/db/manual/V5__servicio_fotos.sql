CREATE TABLE IF NOT EXISTS servicio_fotos (
    id UUID NOT NULL PRIMARY KEY,
    servicio_id UUID NOT NULL REFERENCES servicios(id) ON DELETE CASCADE,
    url TEXT NOT NULL,
    orden INTEGER NOT NULL,
    CONSTRAINT chk_servicio_fotos_orden CHECK (orden >= 0)
);

CREATE INDEX IF NOT EXISTS idx_servicio_fotos_servicio ON servicio_fotos(servicio_id, orden);

INSERT INTO servicio_fotos (id, servicio_id, url, orden)
SELECT gen_random_uuid(), s.id,
       CASE
           WHEN s.imagen_url LIKE '/media/%' THEN s.imagen_url
           ELSE '/media/' || ltrim(s.imagen_url, '/')
       END, 0
FROM servicios s
WHERE s.imagen_url IS NOT NULL
  AND btrim(s.imagen_url) <> ''
  AND NOT EXISTS (
      SELECT 1 FROM servicio_fotos sf WHERE sf.servicio_id = s.id
  );
