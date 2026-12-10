CREATE TABLE IF NOT EXISTS servicios (
    id UUID NOT NULL PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    descripcion TEXT,
    imagen_url TEXT,
    activo BOOLEAN NOT NULL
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

CREATE TABLE IF NOT EXISTS microservicios (
    id UUID NOT NULL PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    video_url TEXT NOT NULL,
    orden INTEGER NOT NULL,
    activo BOOLEAN NOT NULL,
    CONSTRAINT chk_microservicios_orden CHECK (orden >= 0)
);

CREATE TABLE IF NOT EXISTS servicio_microservicio (
    servicio_id UUID NOT NULL,
    microservicio_id UUID NOT NULL,
    PRIMARY KEY (servicio_id, microservicio_id),
    CONSTRAINT fk_servicio_microservicio_servicio FOREIGN KEY (servicio_id)
        REFERENCES servicios (id) ON DELETE CASCADE,
    CONSTRAINT fk_servicio_microservicio_microservicio FOREIGN KEY (microservicio_id)
        REFERENCES microservicios (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS sobre_mi (
    id UUID NOT NULL PRIMARY KEY,
    direccion TEXT NOT NULL,
    frase TEXT NOT NULL,
    foto_url TEXT
);

ALTER TABLE servicios ADD COLUMN IF NOT EXISTS precio NUMERIC(10,2);
ALTER TABLE servicios DROP CONSTRAINT IF EXISTS chk_servicios_precio;
ALTER TABLE servicios ADD CONSTRAINT chk_servicios_precio CHECK (precio >= 0);

ALTER TABLE resenas ADD COLUMN IF NOT EXISTS fecha TIMESTAMPTZ;
UPDATE resenas SET fecha = now() WHERE fecha IS NULL;
ALTER TABLE resenas ALTER COLUMN fecha SET NOT NULL;
