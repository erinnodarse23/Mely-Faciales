# Mely Faciales

[![Repo](https://img.shields.io/badge/GitHub-Mely--Faciales-181717?logo=github)](https://github.com/erinnodarse23/Mely-Faciales)
[![Portafolio](https://img.shields.io/badge/Portafolio-erinnodarse.vercel.app-3b82f6?logo=vercel)](https://erinnodarse.vercel.app)
[![Estado](https://img.shields.io/badge/Estado-Sprint%201%20cerrado-22c55e)](#estado-del-proyecto)
[![Stack](https://img.shields.io/badge/Stack-Java%20%2B%20React-0ea5e9)](#stack)

Web publicitaria para **Mely Faciales**: catálogo de servicios faciales comunes (video **o** hasta 10 fotos, bloque «Incluye») y servicios con opciones variantes (media optativo por opción: **un video o hasta 3 fotos**), sección pública de resultados (evoluciones reales contadas por Mely), muro de reseñas de clientas y contacto directo por WhatsApp. Sin sistema de citas: las citas se gestionan manualmente por WhatsApp.

## Estado del proyecto

Sprint 0 (definición, requisitos, análisis y diseño) y Sprint 1 (implementación) cerrados con el alcance completo: construcciones 1, 2, 3, 4.1, 4.2, 5A, 5B y 6 en **Done**. El modo administrador incluye login discreto en `/acceso`, panel `/panel` protegido por rol `ADMIN`, CRUD de servicios, gestión de resultados y eliminación de reseñas; no publica, aprueba ni edita reseñas. El despliegue queda pendiente para Sprint 2.

El menú público es cerrado: `Inicio | Servicios | Resultados | Reseñas` (`/`, `/servicios`, `/resultados`, `/resenas`).

Verificación vigente: `mvn -B test` → **236 pruebas JUnit 5** en verde; `npm test -- --run` → **54 pruebas Vitest** en verde; `npm run build` → OK.

## Alcance implementado

- `Servicio`: nombre, descripción, precio opcional, activo, `incluye` **o** `opciones[]` (nunca ambos) y `orden` interno no editable. No hay campo de portada en la UI. Tipos: **Servicio común** (video **o** hasta 10 fotos a nivel de servicio; la imagen de portada se deriva de la primera foto) y **Servicio con opciones** (sin `imagenUrl`, `videoUrl` ni `fotoUrls` generales: la media vive solo en cada opción). `spring.servlet.multipart.max-file-size=20MB` y `max-request-size=100MB`, alineados con `MAX_VIDEO=20 MB` de `DiscoMediaStorage`.
- `ServicioOpcion`: `id` estable, nombre, descripción, `incluye`, activo, orden interno y media optativa (**un video o hasta 3 fotos**, excluyentes). La vista reutiliza el carrusel para las mini-galerías de hasta 3 fotos; al editar, el checkbox «Reemplazar medio de esta opción» decide si se sustituye la media anterior. Al desactivar o quitar una opción se conserva la fila y su ID; un ID ajeno al servicio responde 400 con `La opción no pertenece al servicio`.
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

Las migraciones `V7__resultado_casos.sql`, `V8__resena_huellas_bloqueadas.sql` y `V9__opciones_media.sql` son manuales: sobre una base ya creada, ejecútalas en orden con `psql` antes de arrancar el backend (`V8` crea `resena_huellas_bloqueadas` para conservar el bloqueo antiabuso tras eliminar reseñas o servicios; `V9` añade `video_url` y `opcion_fotos` para la media por opción y limpia la media general de los servicios con opciones activas).

Para generar enlaces de WhatsApp, define `MELY_WHATSAPP_NUMERO`; el número no se versiona en `backend/src`. Para la autenticación de administradoras (CU-07), usa variables `MELY_*`; no incluyas claves ni tokens reales en archivos versionados. El login web está en la ruta discreta `/acceso` (no enlazada desde el sitio público) y el footer incluye el acceso exacto `<a href="/acceso" className="footer-acceso">Mely Faciales</a>`. La ruta discreta es una medida de UX; la protección real es una clave fuerte + HTTPS + límite de intentos. En despliegue con HTTPS configura `MELY_COOKIE_SECURE=true`. El redirect posterior al acceso es relativo al origen, saneado mediante `volver` o `Referer`; el logout es POST `/salir` y responde 204.

## Verificación

```bash
cd backend
mvn -B test
mvn -DskipTests package
```

`mvn -B test` ejecuta 236 pruebas JUnit 5 en verde y `mvn -DskipTests package` genera el artefacto `backend/target/mely-faciales.jar`.

```bash
cd frontend
npm test -- --run
npm run build
```

`npm test -- --run` ejecuta 54 pruebas Vitest en verde y `npm run build` genera `frontend/dist/`.

## Despliegue (Sprint 2)

Decisión de despliegue (ADR operativo en `deploy/GUIA-DESPLIEGUE.md`): **Oracle Cloud Always Free** (VM Ampere A1, Ubuntu 24.04, 0 USD/mes) + subdominio gratuito **`melyfaciales.duckdns.org`** + **Caddy** con Let's Encrypt automático, todo en un solo origen HTTPS. El dominio propio queda diferido si la clienta lo solicita. El paquete de `deploy/` está **preparado sin ejecutar**: nada de esto se aprovisiona ni se reinicia desde el repositorio. Los artefactos verificados son `backend/target/mely-faciales.jar` (`mvn -B -DskipTests package`) y `frontend/dist/` (`npm run build`).

**Topología en un solo origen (sin CORS cruzado):**
- Caddy en `:80/:443` sirve `frontend/dist/` con `root * /var/www/mely-faciales/dist`, `file_server` y `try_files {path} /index.html` (SPA fallback para `/`, `/servicios`, `/resultados` y `/resenas`).
- Un `handle` envía `/api/*`, `/acceso*`, `/salir*`, `/panel*` y `/media/*` a `reverse_proxy 127.0.0.1:8080` (Spring sirve `/acceso`, `/panel`, `/salir` y `/media` desde `MELY_MEDIA_DIR`).
- PostgreSQL en la propia VM, puerto 5432 solo por red interna; respaldo diario con `deploy/backup.sh` (retención 14 días) y actualización dinámica de IP con `deploy/duckdns-update.sh` cada 5 min.

**Perfil y configuración obligatoria:**
- `SPRING_PROFILES_ACTIVE=prod` es obligatorio en producción: `application.properties` declara `spring.profiles.default=local` y `application-local.properties` fija la BD local y `mely.cors.origenes` local; sin el perfil `prod` se activarían esos valores.
- `MELY_CORS_ORIGENES=https://melyfaciales.duckdns.org` y `MELY_COOKIE_SECURE=true` para la cookie CSRF sobre HTTPS.
- `/etc/mely-faciales.env` (`chmod 600`, nunca versionado) a partir de la plantilla `deploy/env.example`: `MELY_DB_URL`, `MELY_DB_USER`, `MELY_DB_PASSWORD`, `MELY_ADMIN_CLAVE`, `MELY_ADMIN_USUARIO=mely`, `MELY_WHATSAPP_NUMERO`, `MELY_MEDIA_DIR=/var/lib/mely-faciales/media`, `MELY_CORS_ORIGENES`, `MELY_COOKIE_SECURE=true`, `SPRING_PROFILES_ACTIVE=prod` y, si se ajustan, `MELY_AUTH_INTENTOS`/`MELY_AUTH_BLOQUEO`.

**Pendiente de aportar antes de publicar:**
- VM Oracle creada y su IP pública; token de DuckDNS y los valores `MELY_*` reales (no se versionan claves, tokens ni IPs).

**Checklist de despliegue:**
1. Aprovisionar VM Ampere A1 (Ubuntu 24.04, volumen 20 GB, puertos 80/443 abiertos) y PostgreSQL; ejecutar a mano y en orden `backend/src/main/resources/db/manual/V7__resultado_casos.sql`, `V8__resena_huellas_bloqueadas.sql` y `V9__opciones_media.sql` sobre la base creada por `schema.sql` (`spring.jpa.hibernate.ddl-auto=validate`).
2. Configurar DuckDNS + Caddy/Let's Encrypt (`deploy/Caddyfile`) con el `handle` de reverse proxy; comprobar el SPA fallback y que `/api`, `/acceso`, `/salir`, `/panel` y `/media` alcanzan `127.0.0.1:8080` en el mismo origen.
3. Copiar `backend/target/mely-faciales.jar` a `/opt/mely-faciales/` y `frontend/dist/` a `/var/www/mely-faciales/dist/`; crear `/etc/mely-faciales.env` con permisos `600` e instalar `deploy/mely-faciales.service` con `SPRING_PROFILES_ACTIVE=prod`.
4. SEO y visibilidad: sustituir `og:image` por la URL absoluta `https://melyfaciales.duckdns.org/og-image.png`, añadir `canonical` y `sitemap.xml` con ese origen y dar de alta el sitio en Search Console y Google Business Profile.
5. Backups y mantenimiento: programar `deploy/backup.sh` (`pg_dump` en formato custom + copia de `$MELY_MEDIA_DIR`, 14 días de retención) y `deploy/duckdns-update.sh` cada 5 min según `deploy/duckdns-cron.txt`.
6. Comprobar en vivo `GET /api/csrf` y `X-XSRF-TOKEN` en POST/PUT/DELETE, login en `/acceso` con la clave real (sin exponerla ni agotar intentos), footer exacto `<a href="/acceso" className="footer-acceso">Mely Faciales</a>`, carga de medios (incluido 1 video o hasta 3 fotos por opción y el servicio común intacto) y limpieza tras bajas/duplicados concurrentes (INC-07); verificar que `spring.servlet.multipart.max-file-size=20MB` / `max-request-size=100MB` están alineados con `MAX_VIDEO=20 MB` de `DiscoMediaStorage` y que un video mayor responde `413`.
7. Ejecutar un smoke controlado de INC-02/04/06/07 con marcador QA y limpieza total, sin claves ni datos QA en commits, y registrar la fecha/versión desplegada en `CHANGELOG.md` y `SPRINTBOARD.md`.

Incidencias aún abiertas para Sprint 2: INC-03 (cosmética del 403 de `/salir`), INC-05 restante (OG/keywords por servicio, `canonical` y `sitemap.xml`), CORS de despliegue y evaluación de `UNIQUE`/bloqueo a nivel de BD para la huella y la ventana de IP.

## Enlaces

- Repositorio: https://github.com/erinnodarse23/Mely-Faciales.git
- Portafolio del autor: https://erinnodarse.vercel.app
- GitHub del autor: https://github.com/erinnodarse23

---

*Mely Faciales · Documentación oficial · Sprint 1 cerrado · Actualizado: 2026-12-30*
