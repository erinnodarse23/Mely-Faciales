# Sprintboard — Mely Faciales

## Metodología
Se usa **Scrum** para gestionar el trabajo (sprints, backlog, ceremonias, Definition of Done).
Los artefactos de **modelado UML** (casos de uso, clases del análisis, colaboración) se documentan en `docs/02-modelo-de-analisis.md` y constituyen la salida del flujo de análisis del proyecto.
Duración del sprint: **1 semana**.

## Visión del producto
Dar visibilidad a Mely Faciales mediante una web rápida, móvil y visual, donde las clientas puedan ver servicios de faciales con precio opcional, contenido «Incluye» con video propio o hasta 10 fotos, u opciones variantes con media optativo por opción (un video o hasta 3 fotos, nunca ambos) y un bloque «Sobre mí» fijo, dejar reseñas con 0 a 3 fotos y valoración, y contactar por WhatsApp de forma configurable mediante `MELY_WHATSAPP_NUMERO`, sin pasar por un sistema de citas.

## Roles
- Product Owner: Mely (voz del negocio), Erin Nodarse (traducción a requisitos).
- Scrum Master: Erin Nodarse.
- Development Team: Erin Nodarse (backend Java + frontend React).

## Definition of Ready (DoR)
- La historia tiene actor, criterios de aceptación y prioridad.
- Está vinculada a un requisito RF o a un caso de uso CU.
- No depende de datos pendientes (logo, colores, lista de precios) salvo que esté marcada como bloqueada.

## Definition of Done (DoD)
- El artefacto o código está creado y en el repositorio.
- La documentación correspondiente está actualizada.
- Si es un documento, ha sido revisado contra los lineamientos de análisis del proyecto.
- Si es código, compila y pasa las pruebas automatizadas (233 pruebas JUnit 5 y 52 pruebas Vitest en verde, `npm run build` correcto y `git diff --check` limpio).

## Backlog del producto (priorizado)
| ID | Historia / tarea | Prioridad | Estimación | Sprint |
|---|---|---|---|---|
| DOC-01 | Documentar requisitos funcionales y no funcionales | Alta | 3 | 0 |
| DOC-02 | Documentar modelo de análisis y generar diagramas | Alta | 5 | 0 |
| DOC-03 | Crear README, CHANGELOG y Sprintboard | Media | 2 | 0 |
| DOC-04 | Documentar modelo de diseño y generar diagramas | Alta | 8 | 0 |
| DOC-05 | Reorientar la documentación a Mely Faciales y regenerar diagramas | Alta | 8 | 0 |
| DOC-06 | Documentar arquitectura en capas y flujos alternos | Alta | 5 | 0 |
| DOC-07 | Documentar despliegue y mecanismos de diseño | Alta | 5 | 0 |
| DOC-08 | Documentar modelado web con estereotipos UML | Alta | 5 | 0 |
| DOC-03 | Separar la documentación de diseño en cuatro documentos | Media | 3 | 0 |
| DOC-10 | Documentar patrones de diseño aplicados | Media | 3 | 0 |
| DOC-11 | Documentar diseño de la base de datos | Alta | 5 | 0 |
| DOC-12 | Reorganizar imágenes por documento | Media | 2 | 0 |
| DOC-13 | Documentar el modelo de implementación | Alta | 5 | 0 |
| DOC-14 | Planificar la integración del sistema | Alta | 3 | 0 |
| DOC-15 | Documentar pruebas de caja negra | Alta | 5 | 0 |
| DOC-16 | Documentar pruebas de caja blanca | Media | 5 | 0 |
| DOC-17 | Documentar organización y roles del proyecto | Media | 3 | 0 |
| DOC-18 | Documentar fundamentos de gestión de proyectos | Alta | 5 | 0 |
| DOC-13 | Documentar modelos de mejora de proceso | Media | 5 | 0 |
| DOC-20 | Documentar planificación, integración, monitoreo y control | Media | 5 | 0 |
| DOC-21 | Documentar la gestión de la configuración | Media | 5 | 0 |
| DOC-22 | Documentar buenas prácticas de desarrollo personal | Media | 5 | 0 |
| DOC-23 | Documentar buenas prácticas de métodos ágiles | Media | 5 | 0 |
| RF-01 a RF-12 | Funcionalidades del catálogo de servicios con opciones, precio opcional, video o fotos, reseñas, WhatsApp y admin (RF-11/RF-12 históricos, no vigentes) | Alta | Por estimar | 1 |
| RNF-01 a RNF-10 | Rendimiento, responsive, seguridad, SEO, escalabilidad | Alta | Por estimar | 1 |
| CU-01 a CU-08 | Realizaciones documentadas para Mely Faciales (análisis y diseño) | Alta | 8 | 0 |

## Sprint 0 — Definición y documentación (2026-11-25 → 2026-12-08)
**Objetivo:** definir por completo el sistema (requisitos, análisis y diseño) antes de escribir código.

Progreso del Sprint 0: `██████████ 100%` (31/31 tareas Done).

Conteo actual de artefactos: 50 diagramas de diseño y gestión; 68 diagramas UML en total, con los mismos nombres y rutas.

| Tarea | Estado |
|---|---|
| Crear repositorio y estructura de carpetas | Done |
| README.md | Done |
| CHANGELOG.md | Done |
| SPRINTBOARD.md | Done |
| Extracción de requisitos funcionales y no funcionales | Done |
| Modelo de análisis con referencias a diagramas | Done |
| Exportar 18 diagramas de análisis | Done |
| Documento del Modelo de Diseño | Done |
| 34 diagramas exportados a PNG | Done |
| Actualización de README y CHANGELOG | Done |
| Actualización del Sprintboard | Done |
| Reorientación a Mely Faciales y regeneración de 52 diagramas | Done |
| Diagrama de paquetes y colaboraciones numeradas | Done |
| Arquitectura en capas y flujos alternos del diseño | Done |
| Modelo de despliegue y mecanismos de diseño | Done |
| Modelado web y realización web de CU-07 | Done |
| Separación de la documentación de diseño | Done |
| Patrones de diseño aplicados | Done |
| Diseño de la base de datos | Done |
| Carpetas de imágenes organizadas por documento | Done |
| Modelo de implementación estructurado | Done |
| Plan de construcciones definido | Done |
| Casos de caja negra del CU-03 | Done |
| Camino básico y complejidad ciclomática | Done |
| Planificación y control documentados con cuatro diagramas propios | Done |
| Gestión de la configuración documentada con tres diagramas propios | Done |
| Buenas prácticas de desarrollo personal documentadas con tres diagramas propios | Done |
| Buenas prácticas de métodos ágiles documentadas con tres diagramas propios | Done |
| Roles de gestión mapeados al proyecto | Done |
| Fundamentos de gestión aplicados | Done |
| Modelos de mejora revisados | Done |

## Sprint 1 — Cerrado (implementación)
**Objetivo:** completar la base técnica del backend Spring Boot, el generador de enlaces de WhatsApp (CU-05), el login web real de CU-07 en `/acceso`, la API pública de lectura (4.2), la escritura y edición segura de reseñas (5A), la gestión admin de servicios (5B) y la SPA pública (6), con el catálogo, las reseñas y el formulario admin alineados con el alcance vigente: `incluye` **o** `opciones[]`, `orden` interno no editable y sin portada cargada en la UI; servicio común = video **o** hasta 10 fotos; servicio con opciones = media optativo solo por opción (**un video o hasta 3 fotos**, excluyentes), sin media general; reseña = 0..3 fotos, una por persona (huella) e IP y edición de todos los campos solo durante 5 minutos con token seguro; el admin solo elimina reseñas.

| Construcción | Casos de uso | Componentes que se suman | Estado |
|---|---|---|---|
| 1 | Ninguno (base técnica) | Entidades, enumerados, repositorios, `DiscoMediaStorage`, esquema PostgreSQL, paquetes `domain`, `repository` e `infrastructure` | Done |
| 2 | CU-05 | `GeneradorEnlacesWhatsApp` y `WhatsAppLinkGenerator` con enlace HTTPS configurable mediante `MELY_WHATSAPP_NUMERO` | Done |
| 3 | CU-07 | `AuthService`, `GestionIdentidad`, `Sesion` y regla de rol `ADMIN` | Done |
| 4.1 | CU-07 | Login web/admin, seguridad, CSRF, intentos, logout POST `/salir` → 204 | Done |
| 4.2 | CU-01, CU-02, CU-04 | API pública de lectura (catálogo/detalle/muro) | Done |
| 5 | CU-03, CU-06, CU-08 | `ResenaService.publicar/actualizar/eliminar`, foto opcional, huella/IP y token de edición (5A); gestión admin de servicios y opciones (5B) | Done |
| 6 | Los ocho casos de uso | Cliente React con `/servicios`, selector fotos/video para servicios comunes (hasta 10 fotos) y para cada opción (hasta 3 fotos o 1 video), «Incluye», detalle, muro y formulario admin | Done |

Nota histórica (cierre construcción 1): 22 pruebas JUnit 5 en verde (4 de dominio, 10 de repositorios y 8 de almacenamiento) y único JAR `mely-faciales.jar`. Los paquetes `domain`, `repository` e `infrastructure` quedaron implementados; `controller`, `service` y `dto` solo contenían `package-info.java` al cerrar esa construcción. El alcance nuevo de tratamientos, precios, «Sobre mí» y foto obligatoria quedó entonces diferido a 4 y 5; las entidades/tablas de lectura se crearon después en 4.2 y el alcance se cerró con foto opcional en reseñas. Pruebas integradas en el total de 196 de esa etapa (el total vigente se indica en la verificación vigente).

Construcción 2 verificada: 4 pruebas unitarias del generador de WhatsApp y único JAR `mely-faciales.jar`; integradas en el total de 196 de esa etapa (el total vigente se indica en la verificación vigente).

Construcción 3 verificada: 7 pruebas unitarias de autenticación y único JAR `mely-faciales.jar`; integradas en el total de 196 de esa etapa (el total vigente se indica en la verificación vigente).

Endurecimiento de las construcciones 1 a 3: 35 pruebas de la construcción 1, 8 de la 2 y 10 de la 3, integradas en el total de 196 de esa etapa (el total vigente se indica en la verificación vigente) y único JAR `mely-faciales.jar`.

Construcción 4.1 verificada (CU-07 web): login en `/acceso` con Spring Security (`SecurityConfig`, `AutenticacionMely`, `IntentosAcceso`, `AuthController`, Thymeleaf, `data.sql`), CSRF activo, límite de intentos por IP, logout POST `/salir` → 204 con `X-XSRF-TOKEN` en las peticiones POST/PUT/DELETE y `/panel` protegido por rol ADMIN. Pruebas MockMvc de login, CSRF, límite de intentos y guardas API, integradas en el total de 196 de esa etapa (el total vigente se indica en la verificación vigente) y único JAR `mely-faciales.jar`.

Construcción 4.2 verificada (CU-01/CU-02/CU-04, API lectura): endpoints GET `/api/servicios`, `/api/servicios/{id}` y `/api/resenas`; dominio/esquema `SobreMi`, `Servicio.precio` (opcional), `Resena.fecha` y `GET /api/resenas/{id}` público solo de reseñas PUBLICADAS. Tras la reestructuración, `Servicio` incorpora `incluye` o `opciones[]`, media (video **o** hasta 10 fotos en el servicio común; posteriormente media por opción en V9) y `orden` interno; `GET /api/servicios` devuelve un arreglo de servicios activos, sin `sobreMi`, tratamientos ni carrusel global. Pruebas adaptadas al contrato vigente e integradas en el total de 196 de esa etapa (el total vigente se indica en la verificación vigente) y único JAR `mely-faciales.jar`. Construcciones 1-3, 4.1, 4.2, 5A, 5B y 6 Done; despliegue pendiente para Sprint 2.

Construcción 5A verificada (CU-03/CU-06, API reseñas escritura): `POST /api/resenas` (multipart `datos` + 0..3 fotos, validación, honeypot, CSRF cookie) → 201/400/404; `PUT /api/resenas/{id}` con token seguro y plazo de 5 minutos para editar todos los campos; `DELETE /api/resenas/{id}` (ADMIN + CSRF) → 204/404; `GET /api/csrf` expone el token. Seguridad: CSRF por `CookieCsrfTokenRepository` (`XSRF-TOKEN`), POST público, PUT con token, DELETE solo ADMIN, CORS property-gated (`mely.cors.origenes`). Antiabuso: una reseña por persona (huella) e IP con mensaje exacto `Solo se permite una reseña por persona.`. Pruebas de publicación, edición segura, antiabuso y borrado admin, integradas en el total de 196 de esa etapa (el total vigente se indica en la verificación vigente) y único JAR `mely-faciales.jar`.

Construcción 5B verificada (CU-08, API admin de servicios): GET/POST/PUT/DELETE `/api/servicios`, GET `/api/admin/*` (incluye detalle `/api/admin/servicios/{id}`). ADMIN+CSRF; multipart (`datos` + video **o** hasta 10 fotos); baja lógica `activo=false`; 400 validación/media/parte faltante/JSON ilegible/tipo inválido; 401/403 JSON unificado en `mensaje`; 404 inexistente. Detalle público oculta inactivos; PUT conserva `activo` si se omite; las opciones se sincronizan conservando las filas usadas en reseñas; limpieza de media nueva en fallo de persistencia. Ya no existen `/api/microservicios*` ni los endpoints admin de «Sobre mí», cuyo contenido es fijo en el frontend. El `orden` es interno y no se edita desde el formulario. Pruebas de CRUD, baja lógica (posteriormente sustituida por eliminación física en el incremento de borrado definitivo) y errores JSON integradas en el total de 196 de esa etapa (el total vigente se indica en la verificación vigente) y único JAR `mely-faciales.jar`. Construcciones 1-3, 4.1, 4.2, 5A, 5B y 6 Done; despliegue pendiente para Sprint 2.

Construcción 6 verificada (SPA pública): rutas `/`, `/servicios` y `/resenas`; la home muestra «Sobre mí» fijo; `/servicios` consume el arreglo de servicios activos de `GET /api/servicios` y muestra tarjetas con video o fotos, «Incluye» multilínea u opciones embebidas y precio solo si no es nulo; sin carrusel global ni deep link `?tratamiento=`. El formulario admin ofrece un selector excluyente Fotos/Video, admite hasta 10 fotos con el mensaje `Máximo 10 fotos por servicio.` y conserva el `orden` interno sin exponerlo (alcance posteriormente ampliado con el selector por opción y hasta 3 fotos o 1 video en V9). `mvn -B test` → 196 pruebas JUnit 5 en verde; `npm test -- --run` → 36 pruebas Vitest en verde (cifras de esa etapa; el total vigente se indica en la verificación vigente); `npm run build` correcto; despliegue de `frontend/dist/` pendiente para Sprint 2.

Incremento «Resultados» (Sprint 1, Done): menú cerrado `Inicio | Servicios | Resultados | Reseñas` con ruta `/resultados`; migración manual `V7__resultado_casos.sql`; API pública de lectura y CRUD admin, multipart `datos` + `fotoAntes` + `fotosSesiones`, máximo 10 sesiones y regla determinista de fotos; UI pública y admin con login `ADMIN` y CSRF; sin nombre de clienta.

Incremento «Eliminación definitiva y huella antiabuso» (Sprint 1, Done): `DELETE /api/servicios/{id}` y `DELETE /api/resultados/{id}` borran físicamente las filas y la media asociada; al eliminar un servicio se borran también sus reseñas y fotos y se registran sus `huella_persona` en `resena_huellas_bloqueadas` (migración manual `V8__resena_huellas_bloqueadas.sql`) para impedir nuevas reseñas de esas personas con el mismo mensaje 400 `Solo se permite una reseña por persona.`. La UI admin sustituye «Desactivar» por «Eliminar» con confirmación de borrado definitivo; `activo` permanece en entidad/DTO/esquema y en el filtro público por compatibilidad. Verificación vigente: `mvn -B test` → 233 pruebas JUnit 5 en verde; `npm test -- --run` → 52 pruebas Vitest en verde; `npm run build` correcto; `git diff --check` limpio.

Incremento «Media por opción» (V9, 2026-12-30, Done): migración manual `V9__opciones_media.sql` (`servicio_opciones.video_url`, `opcion_fotos` con FK `ON DELETE CASCADE` y limpieza de media general en servicios con opciones activas); media optativo por opción (**un video o hasta 3 fotos**, excluyentes) con contrato multipart `opcion-<i>-fotos`, `opcion-<i>-video` y `opcion-<i>-reemplazar`, carrusel reutilizado en la vista y checkbox «Reemplazar» al editar. Servicio común (`incluye`) intacto; `spring.servlet.multipart.max-file-size=20MB` y `max-request-size=100MB` alineados con `MAX_VIDEO=20 MB` de `DiscoMediaStorage` (413 por encima de 20 MB). Verificado con `OpcionesMediaTest` (7 pruebas), pruebas backend adaptadas y 52 pruebas Vitest.

## Sprint 2 — Preparado para despliegue (2026-12-30)
**Objetivo:** cerrar el ADR operativo y desplegar el artefacto verificado sin datos QA ni claves versionadas.

| Tarea | Estado | Detalle |
|---|---|---|
| Corrección de INC-02, INC-04, INC-06 e INC-07 | Preparado (verificado por pruebas, pendiente de activar al despliegue) | `3418d45`, `3234856`, `81d692c` y el parche de bloqueo pesimista + traducción de conflictos a `404`/`409` con `ConcurrenciaInc07Test`; el backend local en ejecución conserva bytecode anterior |
| Cierre de QA en vivo y acta de los 15 CP | Done | `d2713bb` y `docs/11-gestion-de-la-calidad-y-pruebas.md` |
| Verificación de artefactos | Done | `mvn -B test` → 233 pruebas JUnit 5; `npm test -- --run` → 52 pruebas Vitest; `mvn -B -DskipTests package` → `backend/target/mely-faciales.jar`; `npm run build` → `frontend/dist/` |
| ADR de hosting, dominio y HTTPS (RNF-07/RNF-05) | Decidido (ADR en `deploy/GUIA-DESPLIEGUE.md`, paquete preparado sin ejecutar) | Oracle Cloud Always Free (VM Ampere A1, Ubuntu 24.04, 0 USD/mes) + subdominio gratuito `melyfaciales.duckdns.org` + Caddy/Let's Encrypt en un solo origen; dominio propio diferido |
| CORS de producción y variables `MELY_*` | Pendiente de aportar | `SPRING_PROFILES_ACTIVE=prod` obligatorio; `MELY_CORS_ORIGENES=https://melyfaciales.duckdns.org`, `MELY_COOKIE_SECURE=true`, `MELY_DB_URL`, `MELY_DB_USER`, `MELY_DB_PASSWORD`, `MELY_ADMIN_CLAVE`, `MELY_WHATSAPP_NUMERO`, `MELY_MEDIA_DIR=/var/lib/mely-faciales/media`; plantilla en `deploy/env.example` |
| Checklist operativo de despliegue | Documentado en `README.md` («Despliegue (Sprint 2)») y `deploy/GUIA-DESPLIEGUE.md` | Migraciones manuales V7/V8/V9 en orden (V9 ya aplicada y verificada en la BD local; en producción ejecutar V7 → V8 → V9 antes de arrancar con `SPRING_PROFILES_ACTIVE=prod`); SPA fallback y reverse proxy de `/api`, `/acceso`, `/salir`, `/media`; HTTPS y cookie segura; backups; `og:image` absoluta, `canonical`/`sitemap.xml`; CSRF y login real; `max-file-size=20MB`/`max-request-size=100MB` alineados con `MAX_VIDEO=20 MB` (413 por encima); media por opción y servicio común intacto; sin datos QA ni huérfanos |
| INC-03 (403 cosmético de `/salir`) e INC-05 restante | Abiertas, no bloqueantes | OG/keywords globales ya implementados; pendientes en INC-05: OG/keywords por servicio, `canonical` y `sitemap.xml` con el origen HTTPS real; registradas en `docs/11`; riesgo de `UNIQUE` sobre huella/IP en BD pendiente de evaluar |

La verificación vigente del DoD es `mvn -B test` → 233 pruebas JUnit 5 y `npm test -- --run` → 52 pruebas Vitest en verde, `npm run build` correcto y `git diff --check` limpio.

## Ceremonias
- **Daily:** asíncrono, registro breve de avances en este archivo.
- **Sprint Review:** al cierre del sprint, revisar DoD y actualizar el CHANGELOG.
- **Retrospectiva:** ajustar estimaciones y DoR para el sprint siguiente.

---

*Mely Faciales - Documentación oficial - Sprint 1 cerrado - Actualizado: 2026-12-30*
