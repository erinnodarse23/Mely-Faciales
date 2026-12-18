CREATE TABLE IF NOT EXISTS resena_servicios (
    resena_id UUID NOT NULL REFERENCES resenas(id) ON DELETE CASCADE,
    servicio_id UUID NOT NULL REFERENCES servicios(id) ON DELETE RESTRICT,
    PRIMARY KEY (resena_id, servicio_id)
);

CREATE TABLE IF NOT EXISTS resena_opciones (
    resena_id UUID NOT NULL REFERENCES resenas(id) ON DELETE CASCADE,
    opcion_id UUID NOT NULL REFERENCES servicio_opciones(id) ON DELETE RESTRICT,
    PRIMARY KEY (resena_id, opcion_id)
);

INSERT INTO resena_servicios (resena_id, servicio_id)
SELECT r.id, r.servicio_id
FROM resenas r
WHERE r.servicio_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM resena_servicios rs
    WHERE rs.resena_id = r.id AND rs.servicio_id = r.servicio_id
  );
