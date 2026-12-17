# Sprintboard — Mely Faciales

## Metodología
Se usa **Scrum** para gestionar el trabajo (sprints, backlog, ceremonias, Definition of Done).
Los artefactos de **modelado UML** (casos de uso, clases del análisis, colaboración) se documentan en `docs/02-modelo-de-analisis.md` y constituyen la salida del flujo de análisis del proyecto.
Duración del sprint: **1 semana**.

## Visión del producto
Dar visibilidad a Mely Faciales mediante una web rápida, móvil y visual, donde las clientas puedan ver servicios de faciales con precio opcional, video propio, «Incluye», opciones variantes y un bloque «Sobre mí», dejar reseñas con foto obligatoria y valoración, y contactar por WhatsApp sin pasar por un sistema de citas.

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
- Si es código, compila y pasa las pruebas básicas (aplica en sprints futuros).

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
| RF-01 a RF-12 | Funcionalidades del catálogo de servicios con opciones, precio opcional, «Sobre mí», reseñas, WhatsApp y admin | Alta | Por estimar | 1 |
| RNF-01 a RNF-10 | Rendimiento, responsive, seguridad, SEO, escalabilidad | Alta | Por estimar | 1 |
| CU-01 a CU-08 | Realizaciones documentadas para Mely Faciales (análisis y diseño) | Alta | 8 | 0 |

## Sprint 0 — Definición y documentación (2026-11-25 → 2026-12-08)
**Objetivo:** definir por completo el sistema (requisitos, análisis y diseño) antes de escribir código.

Progreso del Sprint 0: `██████████ 100%` (31/31 tareas Done).

Conteo actual de artefactos: 50 diagramas de diseño y gestión; 68 diagramas UML en total.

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

## Sprint 1 — Implementación
**Objetivo:** abrir la iteración con la base técnica del backend Spring Boot, el generador de enlaces de WhatsApp (CU-05), el login web real de CU-07 en `/acceso`, la API pública de lectura (4.2), la escritura de reseñas (5A) y la gestión admin de catálogo/Sobre mí (5B), dejando la API completa y probada antes de la UI (6).

| Construcción | Casos de uso | Componentes que se suman | Estado |
|---|---|---|---|
| 1 | Ninguno (base técnica) | Entidades, enumerados, repositorios, `DiscoMediaStorage`, esquema PostgreSQL, paquetes `domain`, `repository` e `infrastructure` y 35 pruebas JUnit 5 | Done |
| 2 | CU-05 | `GeneradorEnlacesWhatsApp` y `WhatsAppLinkGenerator` con su prueba unitaria | Done |
| 3 | CU-07 | `AuthService`, `GestionIdentidad`, `Sesion` y regla de rol `ADMIN` | Done |
| 4.1 | CU-07 | Login web/admin, seguridad, CSRF, intentos | Done |
| 4.2 | CU-01, CU-02, CU-04 | API pública de lectura (catálogo/detalle/muro) | Done (lectura); 5B y 6 pendientes |
| 5 | CU-03, CU-06, CU-08 | `ResenaService.publicar`, foto obligatoria (5A), eliminación admin (5A), gestión de servicios con opciones, precio opcional y «Sobre mí» (5B) | Done (5A+5B) |
| 6 | Los ocho casos de uso | Cliente React con `/servicios` (tarjetas con video, «Incluye» y opciones), `npm run build` y despliegue del `frontend/dist/` | Done (6): 10 pruebas Vitest; despliegue pendiente |

Nota histórica (cierre construcción 1): 22 pruebas JUnit 5 en verde (4 de dominio, 10 de repositorios y 8 de almacenamiento) y único JAR `mely-faciales.jar`. Los paquetes `domain`, `repository` e `infrastructure` quedaron implementados; `controller`, `service` y `dto` solo contenían `package-info.java` al cerrar esa construcción. El alcance nuevo de tratamientos, precios, «Sobre mí» y foto obligatoria quedó entonces diferido a 4 y 5; las entidades/tablas de lectura se crearon después en 4.2 (ver nota de 4.2).

Construcción 2 verificada: 4 pruebas unitarias del generador de WhatsApp (26 en total) y único JAR `mely-faciales.jar`.

Construcción 3 verificada: 7 pruebas unitarias de autenticación (33 en total) y único JAR `mely-faciales.jar`.

Endurecimiento de las construcciones 1 a 3: 53 pruebas en total (35 de la construcción 1, 8 de la 2 y 10 de la 3) y único JAR `mely-faciales.jar`.

Construcción 4.1 verificada (CU-07 web): login en `/acceso` con Spring Security (`SecurityConfig`, `AutenticacionMely`, `IntentosAcceso`, `AuthController`, Thymeleaf, `data.sql`), CSRF activo, límite de intentos por IP, logout POST `/salir` -> `/acceso?salir` y `/panel` protegido por rol ADMIN. 21 pruebas (14 AccesoWeb + 3 AutenticacionMely + 4 IntentosAcceso); base incluida en el total de 132 pruebas y único JAR `mely-faciales.jar`.

Construcción 4.2 verificada (CU-01/CU-02/CU-04, API lectura): endpoints GET /api/servicios, /api/servicios/{id}, /api/resenas; dominio/esquema SobreMi, Servicio.precio (opcional, CHECK >=0), Resena.fecha (TIMESTAMPTZ NOT NULL), GET /api/resenas/{id} público de PUBLICADAS. Tras la reestructuración, `Servicio` incorpora `incluye`, video opcional, `orden` y `opciones[]` embebidas; `GET /api/servicios` devuelve un arreglo de servicios activos, sin `sobreMi`, tratamientos ni carrusel global. 19 pruebas de 4.2 en el total (2 ResenaController + 3 ServicioController + 2 CatalogoDominio + 5 CatalogoRepositorio + 2 ResenaService + 5 ServicioService), adaptadas al contrato vigente; 132 pruebas en total y único JAR `mely-faciales.jar`. Construcciones 1-3, 4.1, 4.2, 5A, 5B y 6 Done; despliegue pendiente.

Construcción 5A verificada (CU-03/CU-06, API reseñas escritura): POST /api/resenas (multipart datos+foto, validación, honeypot, CSRF cookie) -> 201/400/404; DELETE /api/resenas/{id} (ADMIN + CSRF) -> 204/404; GET /api/csrf expone token. Seguridad: CSRF por CookieCsrfTokenRepository (XSRF-TOKEN), POST público /api/resenas, DELETE solo ADMIN, CORS property-gated (mely.cors.origenes). 18 pruebas (15 ResenaEscrituraTest + 3 ResenaServiceTest); incluidas en el total de 132 pruebas y único JAR `mely-faciales.jar`.

Construcción 5B verificada (CU-08, API admin de catálogo): GET/POST/PUT/DELETE `/api/servicios`, GET `/api/admin/*` (incluye detalle `/api/admin/servicios/{id}`). ADMIN+CSRF; multipart (`datos` + imagen/video opcionales); baja lógica `activo=false`; 400 validación/media/parte faltante/JSON ilegible/tipo inválido; 401/403 JSON unificado en `mensaje`; 404 inexistente. Detalle público oculta inactivos; PUT conserva `activo` si se omite; limpieza de media nueva en fallo de persistencia. Ya no existen `/api/microservicios*` ni los endpoints admin de «Sobre mí», cuyo contenido es fijo en el frontend. 16 pruebas (CatalogoAdminTest) + 10 de servicio; 132 pruebas en total y único JAR `mely-faciales.jar`. Construcciones 1-3, 4.1, 4.2, 5A, 5B y 6 Done; despliegue pendiente.

Construcción 6 verificada (SPA pública): rutas `/`, `/servicios` y `/resenas`; la home muestra «Sobre mí» fijo; `/servicios` consume el arreglo de servicios activos de `GET /api/servicios`, ordena por `orden` y muestra tarjetas con video, «Incluye» multilínea, opciones embebidas y precio solo si no es nulo; sin carrusel global ni deep link `?tratamiento=`. `npm run build` y `npm test` en verde (2 archivos, 10 pruebas Vitest); despliegue de `frontend/dist/` pendiente para Sprint 2.

## Sprint 2 — Planificado
- Sprint 2: despliegue y ADRs operativos.

## Ceremonias
- **Daily:** asíncrono, registro breve de avances en este archivo.
- **Sprint Review:** al cierre del sprint, revisar DoD y actualizar el CHANGELOG.
- **Retrospectiva:** ajustar estimaciones y DoR para el sprint siguiente.

---

*Mely Faciales - Documentación oficial - Sprint 1 - Actualizado: 2026-12-17*
