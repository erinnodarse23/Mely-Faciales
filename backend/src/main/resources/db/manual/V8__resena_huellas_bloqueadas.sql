CREATE TABLE IF NOT EXISTS resena_huellas_bloqueadas (
    huella_persona VARCHAR(64) NOT NULL PRIMARY KEY,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
