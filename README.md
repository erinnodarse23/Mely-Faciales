# Mely Faciales

[![Repo](https://img.shields.io/badge/GitHub-Mely--Faciales-181717?logo=github)](https://github.com/erinnodarse23/Mely-Faciales)
[![Portafolio](https://img.shields.io/badge/Portafolio-erinnodarse.vercel.app-3b82f6?logo=vercel)](https://erinnodarse.vercel.app)
[![Estado](https://img.shields.io/badge/Estado-Sprint%201%20cerrado-22c55e)](#estado-del-proyecto)
[![Stack](https://img.shields.io/badge/Stack-Java%20%2B%20React-0ea5e9)](#stack)

Web publicitaria para **Mely Faciales**: catálogo de servicios faciales con video **o** hasta 10 fotos por servicio, bloque «Incluye», opciones variantes, sección pública de resultados (evoluciones reales contadas por Mely), muro de reseñas de clientas y contacto directo por WhatsApp. Sin sistema de citas: las citas se gestionan manualmente por WhatsApp.

## Estado del proyecto

Sprint 0 (definición, requisitos, análisis y diseño) y Sprint 1 (implementación) cerrados con el alcance completo: construcciones 1, 2, 3, 4.1, 4.2, 5A, 5B y 6 en **Done**. El modo administrador incluye login discreto en `/acceso`, panel `/panel` protegido por rol `ADMIN`, CRUD de servicios, gestión de resultados y eliminación de reseñas; no publica, aprueba ni edita reseñas. El despliegue queda pendiente para Sprint 2.

El menú público es cerrado: `Inicio | Servicios | Resultados | Reseñas` (`/`, `/servicios`, `/resultados`, `/resenas`).

Verificación vigente: `mvn -B test` → **220 pruebas JUnit 5** en verde; `npm test -- --run` → **47 pruebas Vitest** en verde; `npm run build` → OK.

## Alcance implementado

- `Servicio`: nombre, descripción, precio opcional, activo, `incluye` **o** `opciones[]` (nunca ambos), video **o** hasta 10 fotos (nunca ambos) y `orden` interno no editable. No hay campo de portada en la UI: la imagen de portada se deriva de la primera foto. Tipos: **Servicio común** y **Servicio con opciones**.
- `ServicioOpcion`: `id` estable, nombre, descripción, `incluye`, activo y orden interno. Al desactivar o quitar una opción se conserva la fila y su ID; un ID ajeno al servicio responde 400 con `La opción no pertenece al servicio`.
- `Resena`: foto opcional (0..3), varias servicios y opciones por reseña, una reseña por persona (huella) e IP con el mensaje exacto `Solo se permite una reseña por persona.` y edición de todos los campos solo durante 5 minutos mediante token seguro. El admin solo elimina reseñas; al eliminar una reseña o un servicio con reseñas, las `huella_persona` quedan bloqueadas en `resena_huellas_bloqueadas` (migración manual `V8__resena_huellas_bloqueadas.sql`) para que esa persona no pueda volver a reseñar.
- `ResultadoCaso`: historias reales sin nombre de clienta (`titulo` corto opcional, máx. 120, solo identifica la historia), con bloque «Antes» (foto y comentario obligatorios redactados por Mely) y hasta 10 `ResultadoSesion` ordenadas (descripción y foto obligatorias). El público solo lee casos activos; la admin crea, edita y **elimina** casos de forma definitiva (caso, sesiones y fotos) desde `/resultados` con login `ADMIN` y CSRF. Migración manual: `backend/src/main/resources/db/manual/V7__resultado_casos.sql`.
- La baja de servicios y resultados es **física** (`DELETE /api/servicios/{id}` y `DELETE /api/resultados/{id}`): se borran las filas y sus archivos de media. Las columnas `activo` se conservan en entidad/DTO/esquema por compatibilidad (`ddl-auto=validate`) y el GET público sigue filtrando `activo=true`, pero la UI admin ya no usa «Desactivar».
- Contenido «Sobre mí» fijo en la SPA. La tabla `sobre_mi` se conserva en el esquema, pero no se expone ni se edita desde la API o la UI. Tampoco están vigentes el carrusel global de tratamientos, el deep link `?tratamiento=` ni `MicroServicio`/`servicio_microservicio` como alcance funcional.
- `GET /api/servicios` devuelve el arreglo de servicios activos (`List<ServicioResumenResponse>`), sin `sobreMi`. El detalle público solo expone opciones activas.
- Enlaces de WhatsApp configurables mediante `MELY_WHATSAPP_NUMERO`; el número no se versiona en el código fuente.

## Equipo

- **Product Owner:** Mely (dueña del negocio) + Erin Nodarse (responsable técnico).
- **Scrum Master / equipo de desarrollo:** Erin Nodarse.

## Stack

- Backend: Java 25 LTS + Spring Boot 4.1 (API REST, Spring Security, Spring Data JPA).
- Frontend: React + TypeScript + Vite + CSS propio (identidad visual rosa/skincare).
- Persistencia: PostgreSQL (H2 en pruebas).
- Despliegue: pendiente de ADR operativo en Sprint 2.

## Estructura del repositorio

- `backend/` — proyecto Maven del servidor (Java 25 LTS + Spring Boot 4.1).
- `backend/src/main/java/com/melyfaciales/` — paquetes `controller` (con `controller.advice`), `dto`, `service` (con `service.exception`), `repository`, `infrastructure` (con `infrastructure.exception` e `infrastructure.security`) y `domain`. Implementa seguridad web, autenticación CU-07, API pública de lectura, reseñas y gestión admin de servicios. La clase `MelyFacialesApplication` permanece en `com.melyfaciales`.
- `frontend/` — cliente React/Vite de la SPA; ver `frontend/README.md`.
- `docs/01` a `docs/18` — documentación de requisitos, análisis, diseño, arquitectura, implementación, integración, calidad y gestión.
- `docs/images/` — 68 diagramas PNG organizados por documento.
- `SPRINTBOARD.md` — planificación Scrum.
- `CHANGELOG.md` — historial de cambios.

Consulta cada documento en `docs/` para requisitos, modelos UML, realizaciones de caso de uso, arquitectura, patrones, base de datos, implementación, integración, pruebas y gestión.

## Ejecución local del backend

```bash
cd backend
mvn spring-boot:run
```

Requiere PostgreSQL corriendo en `localhost:5432` con la base `mely_faciales` existente. `application.properties` define `spring.profiles.default=local`, así que el perfil `local` se activa automáticamente: aporta la conexión de desarrollo, CORS para `http://localhost:5173,http://[::1]:5175` y la configuración local de autenticación mediante variables de entorno `MELY_ADMIN_USUARIO` y `MELY_ADMIN_CLAVE` (sin valores reales versionados). Las pruebas usan H2 y no necesitan PostgreSQL.

Las migraciones `V7__resultado_casos.sql` y `V8__resena_huellas_bloqueadas.sql` son manuales: sobre una base ya creada, ejecútalas en orden con `psql` antes de arrancar el backend (`V8` crea `resena_huellas_bloqueadas` para conservar el bloqueo antiabuso tras eliminar reseñas o servicios).

Para generar enlaces de WhatsApp, define `MELY_WHATSAPP_NUMERO`; el número no se versiona en `backend/src`. Para la autenticación de administradoras (CU-07), usa variables `MELY_*`; no incluyas claves ni tokens reales en archivos versionados. El login web está en la ruta discreta `/acceso` (no enlazada desde el sitio público) y el footer incluye el acceso exacto `<a href="/acceso" className="footer-acceso">Mely Faciales</a>`. La ruta discreta es una medida de UX; la protección real es una clave fuerte + HTTPS + límite de intentos. En despliegue con HTTPS configura `MELY_COOKIE_SECURE=true`. El redirect posterior al acceso es relativo al origen, saneado mediante `volver` o `Referer`; el logout es POST `/salir` y responde 204.

## Verificación

```bash
cd backend
mvn -B test
mvn -DskipTests package
```

`mvn -B test` ejecuta 220 pruebas JUnit 5 en verde y `mvn -DskipTests package` genera el artefacto `backend/target/mely-faciales.jar`.

```bash
cd frontend
npm test -- --run
npm run build
```

`npm test -- --run` ejecuta 47 pruebas Vitest en verde y `npm run build` genera `frontend/dist/`.

## Despliegue (Sprint 2)

ADR operativo y checklist previos al despliegue; **nada de esto se ejecuta ni se reinicia desde el repositorio**. El artefacto verificado es `backend/target/mely-faciales.jar` (`mvn -B -DskipTests package`) y el estático es `frontend/dist/` (`npm run build`).

**Pendiente de aportar antes de publicar:**
- Hosting/VM siempre activa (RNF-07, sin cold starts visibles), dominio y certificado HTTPS.
- Origen HTTPS real para `mely.cors.origenes` (en local se usa `http://localhost:5173,http://[::1]:5175`; `SecurityConfig` no se toca).
- Credenciales y configuración reales por entorno, nunca versionadas: `MELY_DB_URL`, `MELY_DB_USER`, `MELY_DB_PASSWORD`, `MELY_ADMIN_CLAVE` (y `MELY_ADMIN_USUARIO` si difiere del valor por defecto), `MELY_WHATSAPP_NUMERO`, `MELY_MEDIA_DIR`, `MELY_COOKIE_SECURE=true`, y opcionalmente `MELY_AUTH_INTENTOS`/`MELY_AUTH_BLOQUEO`.

**Checklist de despliegue:**
1. Aprovisionar PostgreSQL y ejecutar a mano, en orden, `backend/src/main/resources/db/manual/V7__resultado_casos.sql` y `V8__resena_huellas_bloqueadas.sql` sobre la base creada por `schema.sql` (`spring.jpa.hibernate.ddl-auto=validate`).
2. Configurar HTTPS y el origen exacto del frontend en `mely.cors.origenes`; activar `MELY_COOKIE_SECURE=true` para la cookie CSRF.
3. Exportar las variables `MELY_*` reales y arrancar `mely-faciales.jar` con el perfil adecuado; servir `frontend/dist/` desde el mismo dominio HTTPS.
4. Comprobar en vivo: `GET /api/csrf` y `X-XSRF-TOKEN` en POST/PUT/DELETE, login en `/acceso` con la clave real (sin exponerla ni superar el límite de intentos), footer exacto `<a href="/acceso" className="footer-acceso">Mely Faciales</a>`, carga de medios y limpieza tras bajas/duplicados concurrentes (INC-07).
5. Verificar que `spring.servlet.multipart.max-file-size=6MB` es el límite efectivo por parte (fotos y videos) frente a `MAX_VIDEO=20 MB` de `DiscoMediaStorage`; ajustarlo por configuración antes de publicar videos mayores.
6. Confirmar que no quedan datos QA ni archivos huérfanos y registrar la fecha/versión desplegada en `CHANGELOG.md` y `SPRINTBOARD.md`.

Incidencias aún abiertas para Sprint 2: INC-03 (cosmética del 403 de `/salir`), INC-05 (OG/keywords por servicio), CORS de despliegue y evaluación de `UNIQUE`/bloqueo a nivel de BD para la huella y la ventana de IP.

## Enlaces

- Repositorio: https://github.com/erinnodarse23/Mely-Faciales.git
- Portafolio del autor: https://erinnodarse.vercel.app
- GitHub del autor: https://github.com/erinnodarse23

---

*Mely Faciales · Documentación oficial · Sprint 1 cerrado · Actualizado: 2026-12-29*
