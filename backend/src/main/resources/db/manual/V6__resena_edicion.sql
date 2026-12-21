ALTER TABLE IF EXISTS resenas
    ADD COLUMN IF NOT EXISTS editable_hasta TIMESTAMPTZ;

ALTER TABLE IF EXISTS resenas
    ADD COLUMN IF NOT EXISTS token_edicion_hash VARCHAR(64);

CREATE INDEX IF NOT EXISTS idx_resenas_token_edicion
    ON resenas (token_edicion_hash);
