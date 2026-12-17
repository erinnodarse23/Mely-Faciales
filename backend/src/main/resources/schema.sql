CREATE TABLE IF NOT EXISTS servicios (
    id UUID NOT NULL PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    descripcion TEXT,
    incluye TEXT,
    imagen_url TEXT,
    video_url TEXT,
    precio NUMERIC(10,2),
    orden INTEGER NOT NULL DEFAULT 0,
    activo BOOLEAN NOT NULL,
    CONSTRAINT chk_servicios_precio CHECK (precio IS NULL OR precio >= 0),
    CONSTRAINT chk_servicios_orden CHECK (orden >= 0)
);

CREATE TABLE IF NOT EXISTS servicio_opciones (
    id UUID NOT NULL PRIMARY KEY,
    servicio_id UUID NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    descripcion TEXT,
    incluye TEXT,
    orden INTEGER NOT NULL,
    activo BOOLEAN NOT NULL,
    CONSTRAINT fk_servicio_opciones_servicio FOREIGN KEY (servicio_id)
        REFERENCES servicios (id) ON DELETE CASCADE,
    CONSTRAINT chk_servicio_opciones_orden CHECK (orden >= 0)
);

CREATE TABLE IF NOT EXISTS publicaciones (
    id UUID NOT NULL PRIMARY KEY,
    servicio_id UUID NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    url TEXT NOT NULL,
    descripcion TEXT,
    CONSTRAINT fk_publicaciones_servicio FOREIGN KEY (servicio_id)
        REFERENCES servicios (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS resenas (
    id UUID NOT NULL PRIMARY KEY,
    servicio_id UUID NOT NULL,
    nombre_clienta VARCHAR(80) NOT NULL,
    valoracion INTEGER NOT NULL,
    comentario TEXT NOT NULL,
    foto_url TEXT,
    estado VARCHAR(20) NOT NULL,
    CONSTRAINT fk_resenas_servicio FOREIGN KEY (servicio_id)
        REFERENCES servicios (id) ON DELETE RESTRICT,
    CONSTRAINT chk_resenas_valoracion CHECK (valoracion BETWEEN 1 AND 5),
    CONSTRAINT chk_resenas_estado CHECK (estado = 'PUBLICADA')
);

CREATE TABLE IF NOT EXISTS administradoras (
    id UUID NOT NULL PRIMARY KEY,
    usuario VARCHAR(60) NOT NULL,
    nombre VARCHAR(80) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    CONSTRAINT uq_administradoras_usuario UNIQUE (usuario)
);

CREATE TABLE IF NOT EXISTS sobre_mi (
    id UUID NOT NULL PRIMARY KEY,
    direccion TEXT NOT NULL,
    frase TEXT NOT NULL,
    foto_url TEXT
);

ALTER TABLE servicios ADD COLUMN IF NOT EXISTS incluye TEXT;
ALTER TABLE servicios ADD COLUMN IF NOT EXISTS video_url TEXT;
ALTER TABLE servicios ADD COLUMN IF NOT EXISTS orden INTEGER DEFAULT 0;
UPDATE servicios SET orden = 0 WHERE orden IS NULL;
ALTER TABLE servicios ALTER COLUMN orden SET NOT NULL;

ALTER TABLE resenas ADD COLUMN IF NOT EXISTS fecha TIMESTAMPTZ;
UPDATE resenas SET fecha = now() WHERE fecha IS NULL;
ALTER TABLE resenas ALTER COLUMN fecha SET NOT NULL;
