# Diseño de la base de datos

> **Resumen ejecutivo.** Se derivan las clases persistentes del modelo de diseño, se mapean a tablas de PostgreSQL y se definen las restricciones de integridad. El alcance nuevo añade `precio`, `MicroServicio`, la relación N:M `servicio_microservicio`, `SobreMi` y la foto obligatoria de `Resena`; todo se marca como previsto para las construcciones 4 y 5.

| Campo | Valor |
|---|---|
| Versión | 1.1 |
| Estado | Aprobado para Sprint 0; alcance nuevo previsto para las construcciones 4 y 5 |
| Actualizado | 2026-12-03 |
| Autor | Erin Nodarse |
| Gestión | Scrum |
| Modelado | UML |
| Sprint | 0 |

Navegación: [Modelo de diseño](03-modelo-de-diseno.md) · [Patrones](07-patrones-de-diseno.md) · [Arquitectura](05-descripcion-de-la-arquitectura.md)

## 1. Clases persistentes y temporales
![Clases persistentes](<images/base-de-datos/clases-persistentes.png>)

| Persistentes | Temporales |
|---|---|
| `Servicio`, `MicroServicio`, `SobreMi`, `Publicacion`, `Resena`, `Administradora` | `Sesion`, `ServicioDTO`, `MicroServicioDTO`, `SobreMiDTO`, `ResenaDTO`, `WhatsAppLinkGenerator`, controladores y servicios |

Una clase compuesta por otras persistentes también lo es; por eso `Publicacion` se persiste como parte de `Servicio`. `MicroServicio` es persistente y se relaciona N:M con `Servicio` mediante la tabla de unión `servicio_microservicio`; un tratamiento puede pertenecer a varios servicios grandes. `SobreMi` almacena el primer bloque editable de la página. Las instancias calculadas y los DTO no se almacenan. `MicroServicio`, `SobreMi`, `Servicio.precio` y `Resena.fotoUrl` obligatoria están previstos para las construcciones 4 y 5.

## 2. Mapeo objeto-relacional
| Clase | Tabla | Primary key | Columnas y conversiones |
|---|---|---|---|
| `Servicio` | `servicios` | `id UUID` | `nombre VARCHAR(120)`, `descripcion TEXT`, `imagen_url TEXT`, `precio NUMERIC(10,2)`, `activo BOOLEAN` |
| `MicroServicio` | `microservicios` | `id UUID` | `nombre VARCHAR(120)`, `descripcion VARCHAR(255)`, `video_url TEXT`, `orden INTEGER`, `activo BOOLEAN` |
| `Servicio` ↔ `MicroServicio` | `servicio_microservicio` | `(servicio_id, microservicio_id)` | `servicio_id UUID FK`, `microservicio_id UUID FK` |
| `SobreMi` | `sobre_mi` | `id UUID` | `direccion TEXT`, `frase TEXT`, `foto_url TEXT` |
| `Publicacion` | `publicaciones` | `id UUID` | `servicio_id UUID FK`, `tipo VARCHAR(20)`, `url TEXT`, `descripcion TEXT` |
| `Resena` | `resenas` | `id UUID` | `servicio_id UUID FK`, `nombre_clienta VARCHAR(80)`, `valoracion INTEGER`, `comentario TEXT`, `foto_url TEXT` (obligatoria en 5), `estado VARCHAR(20)`, `fecha TIMESTAMPTZ` |
| `Administradora` | `administradoras` | `id UUID` | `usuario VARCHAR(60) UNIQUE`, `nombre VARCHAR(80)`, `rol VARCHAR(20)` |

`String` se convierte a `VARCHAR` o `TEXT` según longitud, `boolean` a `BOOLEAN`, `int` a `INTEGER` y los enumerados a `VARCHAR` con restricción `CHECK`.

### 2.1 Tipos y restricciones
| Columna | Tipo PostgreSQL | Restricción |
|---|---|---|
| `servicios.id` | `UUID` | `NOT NULL`, clave primaria |
| `servicios.nombre` | `VARCHAR(120)` | `NOT NULL` |
| `servicios.descripcion` | `TEXT` | Opcional |
| `servicios.imagen_url` | `TEXT` | Opcional |
| `servicios.precio` | `NUMERIC(10,2)` | `NOT NULL`, `CHECK (precio >= 0)`; implementado en 4.2 (lectura); gestión en 5 |
| `servicios.activo` | `BOOLEAN` | `NOT NULL` |
| `microservicios.id` | `UUID` | `NOT NULL`, clave primaria; implementado en 4.2 |
| `microservicios.nombre` | `VARCHAR(120)` | `NOT NULL` |
| `microservicios.descripcion` | `VARCHAR(255)` | `NOT NULL` |
| `microservicios.video_url` | `TEXT` | `NOT NULL` |
| `microservicios.orden` | `INTEGER` | `NOT NULL`, `CHECK (orden >= 0)` |
| `microservicios.activo` | `BOOLEAN` | `NOT NULL` |
| `servicio_microservicio.servicio_id` | `UUID` | `NOT NULL`, clave foránea a `servicios(id)` con `ON DELETE CASCADE` |
| `servicio_microservicio.microservicio_id` | `UUID` | `NOT NULL`, clave foránea a `microservicios(id)` con `ON DELETE CASCADE` |
| `sobre_mi.id` | `UUID` | `NOT NULL`, clave primaria; implementado en 4.2 (lectura); gestión en 5 |
| `sobre_mi.direccion` | `TEXT` | `NOT NULL` |
| `sobre_mi.frase` | `TEXT` | `NOT NULL` |
| `sobre_mi.foto_url` | `TEXT` | Opcional |
| `publicaciones.servicio_id` | `UUID` | `NOT NULL`, clave foránea a `servicios(id)` |
| `publicaciones.tipo` | `VARCHAR(20)` | `NOT NULL` |
| `publicaciones.url` | `TEXT` | `NOT NULL` |
| `publicaciones.descripcion` | `TEXT` | Opcional |
| `resenas.servicio_id` | `UUID` | `NOT NULL`, clave foránea a `servicios(id)` |
| `resenas.nombre_clienta` | `VARCHAR(80)` | `NOT NULL` |
| `resenas.valoracion` | `INTEGER` | `NOT NULL`, `CHECK valoracion BETWEEN 1 AND 5` |
| `resenas.comentario` | `TEXT` | `NOT NULL` |
| `resenas.foto_url` | `TEXT` | `NOT NULL`; la foto es obligatoria porque no hay registro de usuarios |
| `resenas.estado` | `VARCHAR(20)` | `NOT NULL`, solo `PUBLICADA` |
| `administradoras.id` | `UUID` | `NOT NULL`, clave primaria |
| `administradoras.usuario` | `VARCHAR(60)` | `NOT NULL`, `UNIQUE usuario` |
| `administradoras.nombre` | `VARCHAR(80)` | `NOT NULL` |
| `administradoras.rol` | `VARCHAR(20)` | `NOT NULL` |

El esquema se versiona en Git junto al código que lo consume en Sprint 1: cada cambio de columna o restricción queda en el mismo commit y se comprueba contra la base de prueba antes de integrarse. No se introduce una herramienta de migración adicional; la evidencia es el propio historial y el modelo relacional referenciado.

`precio`, `microservicios`, `servicio_microservicio`, `sobre_mi` y `resenas.foto_url NOT NULL` están previstos para las construcciones 4 y 5. El `schema.sql` de la construcción 1 conserva solo las cuatro tablas actuales (`servicios`, `publicaciones`, `resenas`, `administradoras`) y no crea estas estructuras.

## 3. Modelo relacional
![Modelo relacional](<images/base-de-datos/modelo-relacional.png>)

## 4. Restricciones de integridad
- `publicaciones.servicio_id` es `NOT NULL` con `ON DELETE CASCADE`: una publicación no existe sin su servicio.
- `resenas.servicio_id` es `NOT NULL` con `ON DELETE RESTRICT`; los servicios se dan de baja con `activo = false` para no perder reseñas.
- `servicio_microservicio` tiene clave primaria compuesta `(servicio_id, microservicio_id)` y ambas claves foráneas con `ON DELETE CASCADE`; la baja de servicios y tratamientos es lógica (`activo = false`) para conservar el historial.
- `resenas.valoracion` tiene `CHECK (valoracion BETWEEN 1 AND 5)` y `estado` solo admite `PUBLICADA`.
- `resenas.foto_url` es `NOT NULL`; la foto es obligatoria porque no hay registro de usuarios. `servicios.precio` es `NOT NULL` y no admite valores negativos.
- `sobre_mi` se concibe como una fila única editable; `foto_url` es opcional. Su contenido se gestiona desde CU-08, sin crear un caso de uso nuevo.
- No hay jerarquías de herencia entre entidades persistentes; los estados se modelan como `VARCHAR` con `CHECK`, equivalente a una sola tabla con discriminador.
- Se usa PostgreSQL relacional en lugar de una BD orientada a objetos: cubre el dominio sin dependencias propietarias ni riesgo de vendor lock-in.

## 5. Trazabilidad
El modelo relacional da soporte a RF-01 a RF-12: RF-03 con foto obligatoria, RF-08 con gestión de servicios, tratamientos, precios y «Sobre mí», RF-10 con `sobre_mi`, RF-11 con `microservicios` y RF-12 con la relación N:M `servicio_microservicio`. También respalda los mecanismos de persistencia y autorización documentados en `docs/05-descripcion-de-la-arquitectura.md`. Las tablas y columnas nuevas están previstas para las construcciones 4 y 5.


Nota: la fila única de sobre_mi se resolverá en 4.3/5; mientras, indFirstByOrderByIdAsc es determinista por id. Índices futuros (no creados aún): 
esenas(estado, fecha DESC, id DESC), publicaciones(servicio_id).
