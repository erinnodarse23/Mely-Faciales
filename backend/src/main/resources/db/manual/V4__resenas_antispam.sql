-- V4: campos de control antispam para reseñas
ALTER TABLE IF EXISTS resenas
    ADD COLUMN IF NOT EXISTS ip_envio VARCHAR(45);

ALTER TABLE IF EXISTS resenas
    ADD COLUMN IF NOT EXISTS huella_persona VARCHAR(64);

CREATE INDEX IF NOT EXISTS idx_resenas_ip_fecha
    ON resenas (ip_envio, fecha);

CREATE INDEX IF NOT EXISTS idx_resenas_huella_persona
    ON resenas (huella_persona);
