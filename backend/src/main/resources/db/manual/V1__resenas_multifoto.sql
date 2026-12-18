ALTER TABLE resenas ADD COLUMN IF NOT EXISTS apellido_clienta VARCHAR(80);

UPDATE resenas SET apellido_clienta = '' WHERE apellido_clienta IS NULL;

ALTER TABLE resenas ALTER COLUMN apellido_clienta SET NOT NULL;

CREATE TABLE IF NOT EXISTS resena_fotos (
    id UUID NOT NULL PRIMARY KEY,
    resena_id UUID NOT NULL,
    url TEXT NOT NULL,
    orden INTEGER NOT NULL,
    CONSTRAINT fk_resena_fotos_resena FOREIGN KEY (resena_id)
        REFERENCES resenas (id) ON DELETE CASCADE,
    CONSTRAINT chk_resena_fotos_orden CHECK (orden >= 0)
);

INSERT INTO resena_fotos (id, resena_id, url, orden)
SELECT gen_random_uuid(), r.id, r.foto_url, 0
FROM resenas r
WHERE r.foto_url IS NOT NULL AND r.foto_url <> ''
  AND NOT EXISTS (
    SELECT 1 FROM resena_fotos rf
    WHERE rf.resena_id = r.id AND rf.url = r.foto_url
  );

CREATE INDEX IF NOT EXISTS idx_resena_fotos_resena ON resena_fotos(resena_id, orden);
