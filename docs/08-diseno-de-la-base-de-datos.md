# Diseño de la base de datos

> **Resumen ejecutivo.** Se derivan las clases persistentes del modelo de diseño, se mapean a tablas de PostgreSQL y se definen restricciones de integridad. Sprint 1 cerrado: lectura 4.2, reseñas 5A, gestión admin de servicios 5B, SPA 6, incremento de resultados, incremento de eliminación definitiva con `resena_huellas_bloqueadas` (V8) e incremento de media por opción con `servicio_opciones.video_url` y `opcion_fotos` (V9) implementados. `microservicios`/`servicio_microservicio` y `sobre_mi` se conservan en esquema como trazabilidad histórica, pero no se exponen en la API/UI vigente.

| Campo | Valor |
|---|---|
| Versión | 1.1 |
| Estado | Sprint 1 cerrado; 1-3, 4.1, 4.2, 5A, 5B y 6 implementadas; despliegue pendiente para Sprint 2 |
| Actualizado | 2026-12-21 |
| Autor | Erin Nodarse |
| Gestión | Scrum |
| Modelado | UML |
| Sprint | 0 |

Navegación: [Modelo de diseño](03-modelo-de-diseno.md) · [Patrones](07-patrones-de-diseno.md) · [Arquitectura](05-descripcion-de-la-arquitectura.md)

## 1. Clases persistentes y temporales
![Clases persistentes](<images/base-de-datos/clases-persistentes.png>)

| Persistentes (vigentes) | Persistentes (históricas, en esquema) | Temporales |
|---|---|---|
| `Servicio`, `ServicioOpcion`, `ServicioFoto`, `Publicacion`, `Resena`, `ResenaFoto`, `ResenaHuellaBloqueada`, `Administradora`, `ResultadoCaso`, `ResultadoSesion` | `MicroServicio`, `SobreMi` y la unión `servicio_microservicio` | `Sesion`, DTOs de request/response, `WhatsAppLinkGenerator`, controladores y servicios |

Una clase compuesta por otras persistentes también lo es; por eso `Publicacion` se persiste como parte de `Servicio` y `ResultadoSesion` como parte de `ResultadoCaso`. `ResenaFoto`, `ServicioFoto` y `ResultadoSesion` almacenan medios ordenados. `MicroServicio` y `SobreMi` se conservan en esquema/base de datos por compatibilidad histórica, pero no participan en la API/UI vigente; «Sobre mí» es contenido fijo del frontend.

## 2. Mapeo objeto-relacional
| Clase | Tabla | Primary key | Columnas y conversiones |
|---|---|---|---|
| `Servicio` | `servicios` | `id UUID` | `nombre VARCHAR(120)`, `descripcion TEXT`, `incluye TEXT`, `imagen_url TEXT`, `video_url TEXT`, `precio NUMERIC(10,2) NULL`, `orden INTEGER`, `activo BOOLEAN` |
| `ServicioOpcion` | `servicio_opciones` | `id UUID` | `servicio_id UUID FK`, `nombre VARCHAR(120)`, `descripcion TEXT`, `incluye TEXT`, `orden INTEGER`, `activo BOOLEAN` |
| `ServicioFoto` | `servicio_fotos` | `id UUID` | `servicio_id UUID FK`, `url TEXT`, `orden INTEGER` |
| `Publicacion` | `publicaciones` | `id UUID` | `servicio_id UUID FK`, `tipo VARCHAR(20)`, `url TEXT`, `descripcion TEXT` |
| `Resena` | `resenas` | `id UUID` | `servicio_id UUID FK` (compatibilidad), `nombre_clienta VARCHAR(80)`, `apellido_clienta VARCHAR(80)`, `valoracion INTEGER`, `comentario TEXT`, `foto_url TEXT NULL` (compatibilidad), `estado VARCHAR(20)`, `fecha TIMESTAMPTZ`, `ip_envio VARCHAR(45)`, `huella_persona VARCHAR(64)`, `editable_hasta TIMESTAMPTZ`, `token_edicion_hash VARCHAR(64)` |
| `ResenaFoto` | `resena_fotos` | `id UUID` | `resena_id UUID FK`, `url TEXT`, `orden INTEGER` |
| `Resena` ↔ `Servicio` | `resena_servicios` | `(resena_id, servicio_id)` | relación N:M |
| `Resena` ↔ `ServicioOpcion` | `resena_opciones` | `(resena_id, opcion_id)` | relación N:M |
| `Administradora` | `administradoras` | `id UUID` | `usuario VARCHAR(60) UNIQUE`, `nombre VARCHAR(80)`, `rol VARCHAR(20)` |
| `ResultadoCaso` | `resultado_casos` | `id UUID` | `titulo VARCHAR(120) NULL`, `comentario_antes TEXT`, `foto_antes_url TEXT`, `orden INTEGER`, `activo BOOLEAN` |
| `ResultadoSesion` | `resultado_sesiones` | `id UUID` | `caso_id UUID FK`, `descripcion TEXT`, `foto_url TEXT`, `orden INTEGER` |
| `ResenaHuellaBloqueada` | `resena_huellas_bloqueadas` | `huella_persona VARCHAR(64)` | `creado_en TIMESTAMPTZ` (bloqueo antiabuso persistente tras eliminar reseñas o servicios) |
| `SobreMi` (histórico) | `sobre_mi` | `id UUID` | `direccion TEXT`, `frase TEXT`, `foto_url TEXT` (no expuesta en API/UI) |
| `MicroServicio` (histórico) | `microservicios` | `id UUID` | `nombre`, `descripcion`, `video_url`, `orden`, `activo` (no expuesta en API/UI) |
| `Servicio` ↔ `MicroServicio` (histórico) | `servicio_microservicio` | `(servicio_id, microservicio_id)` | unión N:M conservada en esquema |

`String` se convierte a `VARCHAR` o `TEXT` según longitud, `boolean` a `BOOLEAN`, `int` a `INTEGER` y los enumerados a `VARCHAR` con restricción `CHECK`.

### 2.1 Tipos y restricciones
| Columna | Tipo PostgreSQL | Restricción |
|---|---|---|
| `servicios.id` | `UUID` | `NOT NULL`, clave primaria |
| `servicios.nombre` | `VARCHAR(120)` | `NOT NULL` |
| `servicios.descripcion` | `TEXT` | Opcional |
| `servicios.incluye` | `TEXT` | Opcional; exclusivo con `opciones[]` a nivel de negocio |
| `servicios.imagen_url` | `TEXT` | Opcional; portada derivada de la primera foto |
| `servicios.video_url` | `TEXT` | Opcional; exclusivo con fotos a nivel de negocio |
| `servicios.precio` | `NUMERIC(10,2)` | Opcional, `CHECK (precio IS NULL OR precio >= 0)` |
| `servicios.orden` | `INTEGER` | `NOT NULL`, `CHECK (orden >= 0)`, interno |
| `servicios.activo` | `BOOLEAN` | `NOT NULL`; se conserva por compatibilidad de esquema y filtro del GET público; la baja admin es física |
| `servicio_opciones.id` | `UUID` | `NOT NULL`, clave primaria; ID estable |
| `servicio_opciones.servicio_id` | `UUID` | `NOT NULL`, FK a `servicios(id)` con `ON DELETE CASCADE` |
| `servicio_opciones.nombre` | `VARCHAR(120)` | `NOT NULL` |
| `servicio_opciones.orden` | `INTEGER` | `NOT NULL`, `CHECK (orden >= 0)` |
| `servicio_opciones.activo` | `BOOLEAN` | `NOT NULL` |
| `servicio_fotos.servicio_id` | `UUID` | `NOT NULL`, FK a `servicios(id)` con `ON DELETE CASCADE` |
| `servicio_fotos.url` | `TEXT` | `NOT NULL` |
| `servicio_fotos.orden` | `INTEGER` | `NOT NULL`, `CHECK (orden >= 0)` |
| `publicaciones.servicio_id` | `UUID` | `NOT NULL`, FK a `servicios(id)` con `ON DELETE CASCADE` |
| `publicaciones.tipo` | `VARCHAR(20)` | `NOT NULL` |
| `publicaciones.url` | `TEXT` | `NOT NULL` |
| `resenas.servicio_id` | `UUID` | `NOT NULL`, FK a `servicios(id)` con `ON DELETE RESTRICT` (compatibilidad histórica) |
| `resenas.nombre_clienta` | `VARCHAR(80)` | `NOT NULL` |
| `resenas.apellido_clienta` | `VARCHAR(80)` | `NOT NULL` |
| `resenas.valoracion` | `INTEGER` | `NOT NULL`, `CHECK valoracion BETWEEN 1 AND 5` |
| `resenas.comentario` | `TEXT` | `NOT NULL` |
| `resenas.foto_url` | `TEXT` | Opcional (compatibilidad; fotos vigentes en `resena_fotos`) |
| `resenas.estado` | `VARCHAR(20)` | `NOT NULL`, solo `PUBLICADA` |
| `resenas.fecha` | `TIMESTAMPTZ` | `NOT NULL` |
| `resenas.ip_envio` | `VARCHAR(45)` | Opcional; control antispam |
| `resenas.huella_persona` | `VARCHAR(64)` | Opcional; una reseña por persona |
| `resenas.editable_hasta` | `TIMESTAMPTZ` | Opcional; plazo de edición de 5 minutos |
| `resenas.token_edicion_hash` | `VARCHAR(64)` | Opcional; hash del token de edición |
| `resena_fotos.resena_id` | `UUID` | `NOT NULL`, FK a `resenas(id)` con `ON DELETE CASCADE` |
| `resena_fotos.orden` | `INTEGER` | `NOT NULL`, `CHECK (orden >= 0)` |
| `resena_servicios` | PK compuesta | FK a `resenas` (CASCADE) y `servicios` (RESTRICT) |
| `resena_opciones` | PK compuesta | FK a `resenas` (CASCADE) y `servicio_opciones` (RESTRICT) |
| `administradoras.usuario` | `VARCHAR(60)` | `NOT NULL`, `UNIQUE usuario` |
| `administradoras.rol` | `VARCHAR(20)` | `NOT NULL` |
| `resultado_casos.titulo` | `VARCHAR(120)` | Opcional; solo identifica la historia, sin nombre de clienta |
| `resultado_casos.comentario_antes` | `TEXT` | `NOT NULL`, no vacío |
| `resultado_casos.foto_antes_url` | `TEXT` | `NOT NULL`, no vacía |
| `resultado_casos.orden` | `INTEGER` | `NOT NULL DEFAULT 0`, `CHECK (orden >= 0)` |
| `resultado_casos.activo` | `BOOLEAN` | `NOT NULL DEFAULT TRUE`; se conserva por compatibilidad de esquema y filtro del GET público; la baja admin es física |
| `resena_huellas_bloqueadas.huella_persona` | `VARCHAR(64)` | `NOT NULL`, clave primaria; huella de una reseña eliminada |
| `resena_huellas_bloqueadas.creado_en` | `TIMESTAMPTZ` | `NOT NULL DEFAULT now()` |
| `resultado_sesiones.caso_id` | `UUID` | `NOT NULL`, FK a `resultado_casos(id)` con `ON DELETE CASCADE` |
| `resultado_sesiones.descripcion` | `TEXT` | `NOT NULL`, no vacía |
| `resultado_sesiones.foto_url` | `TEXT` | `NOT NULL`, no vacía |
| `resultado_sesiones.orden` | `INTEGER` | `NOT NULL`, `CHECK (orden >= 0)` |

El esquema se versiona en Git junto al código que lo consume: `schema.sql` define la base, los scripts `db/manual/V1__...V6__...` conservan la evolución histórica, `db/manual/V7__resultado_casos.sql` incorpora las tablas de resultados, `db/manual/V8__resena_huellas_bloqueadas.sql` incorpora el bloqueo persistente de huellas y `db/manual/V9__opciones_media.sql` añade `servicio_opciones.video_url`, la tabla `opcion_fotos` (FK `opcion_id` `ON DELETE CASCADE`) y limpia la media general de los servicios con opciones activas, todos de forma manual. No se introduce una herramienta de migración automática adicional; la evidencia es el historial y los scripts versionados.

## 3. Modelo relacional
![Modelo relacional](<images/base-de-datos/modelo-relacional.png>)

## 4. Restricciones de integridad
- `publicaciones.servicio_id` y `servicio_fotos.servicio_id` son `NOT NULL` con `ON DELETE CASCADE`: no existen sin su servicio.
- `resenas.servicio_id` es `NOT NULL` con `ON DELETE RESTRICT` y `resena_servicios` referencia `servicios(id)` con `RESTRICT`: al eliminar un servicio, `ServicioService` borra primero sus reseñas (y las fotos en disco) y guarda cada `huella_persona` en `resena_huellas_bloqueadas` antes de borrar el servicio; las cascadas de `resena_fotos`, `resena_servicios` y `resena_opciones` limpian las tablas dependientes.
- `resena_huellas_bloqueadas.huella_persona` es PK y `ResenaService` la consulta en `publicar` y `editar`: una persona cuyas reseñas fueron eliminadas no puede volver a reseñar (400 `Solo se permite una reseña por persona.`).
- `servicio_opciones` conserva IDs estables; al quitar/desactivar una opción no se rompe el historial de reseñas.
- `resenas.valoracion` tiene `CHECK (valoracion BETWEEN 1 AND 5)` y `estado` solo admite `PUBLICADA`.
- `resena_fotos` admite 0..3 fotos por reseña (regla de negocio en servicio/controlador; orden y FK en BD).
- `resultado_sesiones.caso_id` es `NOT NULL` con `ON DELETE CASCADE`: al eliminar un caso se borran sus sesiones y sus fotos en disco. Cada caso admite máximo 10 sesiones (regla de negocio) y `orden >= 0` en ambas tablas.
- `sobre_mi`, `microservicios` y `servicio_microservicio` se conservan en esquema por compatibilidad histórica, pero no se exponen en la API/UI vigente.
- No hay jerarquías de herencia entre entidades persistentes; los estados se modelan como `VARCHAR` con `CHECK`.

## 5. Trazabilidad
El modelo relacional da soporte a RF-01 a RF-12: catálogo y detalle de servicios (RF-01/RF-02), reseñas con 0..3 fotos y valoraciones (RF-03/RF-04), administración de servicios/opciones (RF-08) y contacto por WhatsApp (RF-05). RF-10, RF-11 y RF-12 quedan como trazabilidad histórica: `sobre_mi`, `microservicios` y `servicio_microservicio` permanecen en esquema pero no se exponen en la API/UI vigente.

Índices vigentes/futuros: ya existen índices en `resena_fotos`, `resena_servicios`/`resena_opciones` por PK, `servicio_fotos(servicio_id, orden)`, `resenas(ip_envio, fecha)`, `resenas(huella_persona)`, `resultado_casos(activo, orden)` y `resultado_sesiones(caso_id, orden)`; se pueden añadir índices adicionales si el volumen lo exige.
