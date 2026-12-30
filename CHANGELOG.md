# Changelog

Todos los cambios relevantes de este proyecto se documentan aquí.
El formato sigue *Keep a Changelog* y la versión sigue *Semantic Versioning*.

## [Unreleased]
### Fixed (reemplazo de fotos en servicio común, 2026-12-30)
- Corregido el bug por el que marcar «Reemplazar fotos actuales al guardar» sin seleccionar fotos nuevas en un servicio común no borraba las fotos existentes: `appendServicioForm` (`frontend/src/api/client.ts`) ahora añade la parte multipart `reemplazar=true` solo cuando `!conOpciones && payload.reemplazarFotos === true`; `ServicioAdminController.actualizar` la lee y la propaga como último parámetro de `GestionServicios.actualizarServicio` → `ServicioService.actualizarServicio/actualizarServicioBloqueada`, donde la rama `!conOpciones` incluye `|| reemplazar` para limpiar `imagen_url`, `video_url` y `servicio_fotos`, dejar `imagenFinal`/`videoFinal` a `null` y programar las URLs anteriores en la limpieza `afterCommit` idempotente best-effort ya existente. Sin cambios en `ServicioRequest`, en el esquema ni en el contrato de media por opción (`opcion-<i>-reemplazar`), y sin tocar `@Lock(PESSIMISTIC_WRITE)`, `conConflictoServicio` (INC-07), las validaciones de 10 fotos / exclusividad video-fotos / 20 MB ni la UI del checkbox.
- Nuevas pruebas: 3 integraciones en `OpcionesMediaTest` (reemplazar sin fotos nuevas borra fotos y archivos sin huérfanos, sin `reemplazar` conserva la foto, reemplazar con foto nueva deja solo la nueva) y 2 pruebas frontend (`client.test.ts` envía `reemplazar` solo en servicios comunes con `reemplazarFotos: true`; `App.test.tsx` edición del servicio común con el checkbox marcado envía `reemplazarFotos: true` y `fotos: []`).
- Verificación vigente: `mvn -B test` → 236 pruebas JUnit 5; `npm test -- --run` → 54 pruebas Vitest; `npm run build` → OK; `mvn -B -DskipTests package` → `backend/target/mely-faciales.jar`.

### Added (media por opción, 2026-12-30)
- Migración manual `V9__opciones_media.sql`: `servicio_opciones.video_url`, tabla `opcion_fotos` (`opcion_id` FK `ON DELETE CASCADE`, `url`, `orden`, índice) y limpieza de `imagen_url`, `video_url` y `servicio_fotos` en servicios con opciones activas. `schema.sql` y `V1..V8*` intactos; las pruebas H2 (`ddl-auto=create-drop`) crean el esquema desde las entidades.
- Media propio y optativo por opción: **un video o hasta 3 fotos** (excluyentes, máx. 3 fotos y 1 video por opción). Los servicios con `opciones[]` ya no escriben, leen ni muestran `imagenUrl`, `videoUrl` ni `fotoUrls` a nivel de servicio; los servicios comunes (`incluye`) conservan intactos su video o hasta 10 fotos, el bloque «Incluye», el formulario y la vista.
- Contrato multipart admin por posición en `datos.opciones`: `opcion-<i>-fotos` (repetible), `opcion-<i>-video` (único) y `opcion-<i>-reemplazar` (`"true"` al editar); partes generales `video`/`fotos` solo para servicios comunes. Entidad `OpcionFoto`, `ServicioOpcion.videoUrl`/`fotos`, `OpcionResponse.videoUrl`/`fotoUrls` y DTO interno `OpcionMedia`.
- `application.properties` y `application-test.properties`: `spring.servlet.multipart.max-file-size=20MB` y `max-request-size=100MB`, alineados con `MAX_VIDEO=20 MB` de `DiscoMediaStorage` (sin el tope efectivo anterior de 6 MB); `ApiExceptionHandler` responde `413` por encima de 20 MB.
- Vista `ContenidoServicio.tsx`: carrusel reutilizable (`GaleriaFotos`) para las mini-galerías de hasta 3 fotos por opción y video por opción, sin media general arriba en servicios con opciones. Admin `ServicioFormModal.tsx`: selector «Medio del servicio» → selector por opción (Fotos / Video, hasta 3 fotos y checkbox «Reemplazar medio de esta opción» al editar).
- Verificación vigente: `mvn -B test` → 236 pruebas JUnit 5 (incluye 7 nuevas en `OpcionesMediaTest`); `npm test -- --run` → 54 pruebas Vitest; `npm run build` → OK; `mvn -B -DskipTests package` → `backend/target/mely-faciales.jar`.

### Added (visual y SEO, 2026-12-29)
- `cabdf61` — imágenes decorativas `hero-facial.webp`, `banner-skincare.webp` y `og-image.png` integradas en el hero y los encabezados, con paleta rosa/skincare y sin regenerar los assets protegidos con IA.
- `703cce5` — metadatos globales Open Graph (`og:type`, `og:title`, `og:description`, `og:image=/og-image.png`, `og:image:width=1200`, `og:image:height=630`, `og:image:alt`) y `keywords` en `index.html`; hueco `FOTO_SOBRE_MI = ''` en «Sobre mí» a la espera de la foto real de Mely.
- `b4cd99c` — `logo.jpg` compuesto dentro del círculo izquierdo de `og-image.png`, conservando 1200×630, el degradado crema, el círculo tenue y los frascos/pétalos de la derecha; PNG real de 178.327 B sin texto añadido.
- `1efd475` — borde difuminado del hero sin marco: `border: 0`, `border-radius: 0`, `box-shadow: none` y máscara lineal por lados para fundar la foto con el degradado crema.
- `701175d` — encuadre del hero recortando el espacio lino izquierdo solo por CSS (`height: 26rem` y `object-position: 100% 50%`), aprobado por la clienta junto al difuminado.
- `e771fa5` — `banner-skincare.webp` como fondo global de `body` bajo un velo `.82` (contraste AA 4,55:1 con `--texto-suave`), retirándolo de los encabezados `.servicios-hero`.
- `8ec00cb` — encabezados de Servicios y Resultados unificados con Reseñas (`.resenas-cabecera` + `.section-heading`, sin tarjeta ni borde), `#resenas` transparente para mostrar el fondo de `body` y reglas `.servicios-hero*` retiradas, dejando «Sobre mí» intacto.

Sin cambios en el alcance funcional ni en las cifras vigentes en ese momento (ver «Alcance cerrado» para el estado actual tras el incremento de media por opción).

### Fixed (QA 2026-12-29 y preparación de Sprint 2)
- INC-07: serialized la baja y la edición concurrente de servicios y reseñas con `@Lock(LockModeType.PESSIMISTIC_WRITE)` sobre la fila en `ResenaService.editar/eliminar` y `ServicioService.actualizarServicio/eliminarServicio`, y tradujo los conflictos residuales (`ObjectOptimisticLockingFailureException`, `ObjectDeletedException`, `StaleStateException`, `EntityNotFoundException`, `PessimisticLockingFailureException` y `DataIntegrityViolationException`) a `404`/`409` en servicios y `ApiExceptionHandler`, sin `500` ni archivos huérfanos. La limpieza `afterCommit` permanece idempotent y best-effort y la lectura `/media/**` no se modifica. `ConcurrenciaInc07Test` añade 3 pruebas con `CountDownLatch` sobre H2 (`mely.media.dir=target/test-media`) para doble `DELETE /api/servicios/{id}`, doble `DELETE /api/resenas/{id}` (una sola huella bloqueada) y doble `PUT /api/resenas/{id}` con el mismo token.
- `3418d45` — INC-02: mensaje determinista para comentario vacío en reseñas.
- `3234856` — INC-04: `incluye` y `opciones[]` activas son excluyentes en el catálogo.
- `81d692c` — INC-06: CORS local amplía el origen IPv6 de Vite (`http://[::1]:5175`) junto a `http://localhost:5173` en `application-local.properties`.
- `d2713bb` — acta de la QA en vivo del 29 de diciembre de 2026 y registro de los 15 CP ejecutados en `docs/11-gestion-de-la-calidad-y-pruebas.md`.
- Verificación vigente: `mvn -B test` → 236 pruebas JUnit 5; `npm test -- --run` → 54 pruebas Vitest; `npm run build` → OK; `mvn -B -DskipTests package` → `backend/target/mely-faciales.jar`.

### Added
- Sección pública «Resultados» en `/resultados` con menú cerrado `Inicio | Servicios | Resultados | Reseñas`: cada historia muestra «Antes» (foto + comentario de Mely) y `Sesión 1`, `Sesión 2`, … con descripción y foto en orden, sin nombre de clienta ni imágenes decorativas; `titulo` corto opcional (máx. 120) solo identifica la historia.
- Migración manual `V7__resultado_casos.sql` (`resultado_casos`, `resultado_sesiones` con FK `ON DELETE CASCADE`, checks de `orden >= 0` y campos no vacíos, índices); `schema.sql` y `V1..V6` sin cambios.
- Migración manual `V8__resena_huellas_bloqueadas.sql` (`resena_huellas_bloqueadas` con `huella_persona VARCHAR(64)` PK y `creado_en TIMESTAMPTZ`), entidad `ResenaHuellaBloqueada` y repositorio asociado para conservar el bloqueo antiabuso tras eliminar reseñas o servicios. En pruebas H2 (`ddl-auto=create-drop`) la tabla se crea desde la entidad; en local/producción requiere ejecutar el script a mano antes de arrancar el backend.
- API pública `GET /api/resultados` y `GET /api/resultados/{id}` (404 si inexistente o inactivo) y API admin `GET /api/admin/resultados`, `GET /api/admin/resultados/{id}`, `POST /api/resultados`, `PUT /api/resultados/{id}`, `DELETE /api/resultados/{id}` (eliminación física del caso, sus sesiones y su media), con multipart `datos` + `fotoAntes` + `fotosSesiones` repetidas y regla determinista de conservación/reemplazo según `id` y `nuevaFoto`; máximo 10 sesiones y limpieza de media nuevo si falla la persistencia.
- UI admin en `/resultados` (con login `ADMIN`) para crear, editar (agregar, quitar sesiones; conservar o reemplazar fotos) y eliminar casos de forma definitiva; 11 pruebas JUnit 5/MockMvc y 11 pruebas Vitest nuevas en esa etapa.

### Changed
- `Header.tsx` y `App.tsx`: menú cerrado de cuatro enlaces y ruta `/resultados` (la etiqueta de inicio pasa de «Sobre mí» a «Inicio»); `App.test.tsx` actualizado en consecuencia.
- `SecurityConfig.java`: `/resultados` permitAll junto a `/servicios` y `/resenas`; GET público `/api/resultados` y `/api/resultados/*` permitAll; escrituras `/api/resultados*` restringidas a `hasRole("ADMIN")` con CSRF activo.
- `DELETE /api/servicios/{id}` pasa de baja lógica (`activo=false`) a **borrado físico**: elimina el servicio, opciones, fotos, publicaciones y reseñas asociadas junto con sus archivos de media, y bloquea las `huella_persona` de esas reseñas en `resena_huellas_bloqueadas`. `ResenaService.publicar/editar` consulta esa tabla y responde 400 `Solo se permite una reseña por persona.` a las personas bloqueadas, igual que tras `DELETE /api/resenas/{id}`.
- Frontend: «Desactivar» sustituido por «Eliminar» en tarjetas y detalles de `Servicios` y `Resultados`, con confirmaciones explícitas de borrado definitivo y clientes `eliminarServicio`/`eliminarResultado`.
- Las columnas `activo` permanecen en entidades, DTOs y esquema por `ddl-auto=validate` y el GET público sigue filtrando `activo=true`, pero ya no se usan para ocultar servicios ni casos desde la UI admin.
- Verificación vigente: `mvn -B test` → 236 pruebas JUnit 5; `npm test -- --run` → 54 pruebas Vitest; `npm run build` → OK.

### Fixed
- Contrato 5B compactado: el detalle público oculta servicios inactivos y se añade `GET /api/admin/servicios/{id}` para gestión admin; `activo` se preserva en PUT cuando se omite.
- Errores `ResponseStatusException` unificados como JSON con `mensaje`; media nueva se elimina best-effort si falla la persistencia, sin borrar la anterior.
- Todo el error JSON de `/api/**` usa la clave `mensaje` (401/403 incluidos); se añaden handlers para JSON ilegible, tipo de parámetro inválido, exceso de tamaño y multipart inválido.
- En el contrato 5B anterior el `Location` del POST apuntaba a `GET /api/admin/microservicios/{id}` y `precio` era obligatorio en `ServicioRequest`; ambos fueron reestructurados después (ver entradas de servicios con `incluye`, `opciones[]` y precio opcional). La reseña expone `GET /api/resenas/{id}` público solo si está PUBLICADA (404 si no).
- Endurecimiento de pruebas MockMvc/servicio para detalle admin/público, 404 con JSON y conservación de `activo`; total 136 pruebas en su momento, 132 tras la limpieza del contrato de «Sobre mí» (cifras históricas; el total vigente se indica en «Alcance cerrado»).
- `HttpStatus.PAYLOAD_TOO_LARGE` sustituido por `HttpStatus.CONTENT_TOO_LARGE` en el handler de exceso de tamaño; desaparece el warning de deprecación en Spring Framework 7.

### Changed
- `GET /api/servicios` devuelve ahora un arreglo de servicios activos (`List<ServicioResumenResponse>`) sin `sobreMi`; se eliminaron los endpoints admin de «Sobre mí», sus DTOs y los métodos de servicio asociados. La entidad, el repositorio y la tabla `sobre_mi` se conservan, pero no participan en el runtime de la API.
- `ApiExceptionHandler` movido a `controller.advice`; `CredencialesInvalidasException` a `service.exception` y `MediaInvalidoException` a `infrastructure.exception`, con imports y `package-info.java` actualizados. El frontend consume `getServicios()` y la home mantiene «Sobre mí» fijo.

### Added
- Construcción 6 (servicios): `/servicios` muestra tarjetas simples con video propio, bloque «Incluye» multilínea, opciones embebidas y precio solo si no es nulo; el detalle reutiliza el mismo contenido y conserva el CTA contextual por WhatsApp.
- Construcción 6 iniciada (UI pública MVP): scaffold Vite + React + TypeScript en `frontend/` con catálogo/carrusel/servicios/reseñas, salto servicio→tratamiento con deep link y WhatsApp; proxy Vite para desarrollo. Estado inicial del scaffold, sustituido después por el contrato vigente (ver entrada de FASE 2 en Changed).
- Construcción 6 (rediseño UI): landing convertida en SPA con React Router (`/`, `/servicios`, `/resenas`); menú de tres secciones con enlace activo, Instagram como icono fuera del menú, deep link de tratamientos conservado en ese paso y CTAs de WhatsApp reducidos a header y detalle de servicio. El deep link se retiró después junto con el carrusel y los tratamientos (ver entrada de FASE 2 en Changed).
- Construcción 6 (ajustes UX): en `/servicios` el catálogo va antes que los procedimientos y «Tratamientos» pasa a «Procedimientos» en los textos visibles; el formulario de reseñas se abre con «Agregar reseña» y se cierra tras publicar; CTA del header renombrado a «Contáctame» con icono de WhatsApp.
- Construcción 5A (CU-03/CU-06): API de reseñas de escritura (POST /api/resenas multipart datos+foto, 201/400/404; DELETE /api/resenas/{id} admin 204/404), validación/antispam honeypot, CSRF por cookie (GET /api/csrf, XSRF-TOKEN) y CORS property-gated. 16 pruebas nuevas; total 111.
- Construcción 4.2 (CU-01/CU-02/CU-04, API pública de lectura, Sprint 1): endpoints GET /api/servicios (catálogo sobreMi+servicios activos+tratamientos activos), /api/servicios/{id} (detalle con tratamientos activos ordenados, publicaciones, `videoUrl`=primer VIDEO o imagen de respaldo; 404 si no existe) y /api/resenas (PUBLICADA por fecha desc, id desc); dominio/esquema MicroServicio, SobreMi, Servicio.precio (NUMERIC 10,2 opcional, CHECK >=0), N:M servicio_microservicio, Resena.fecha (TIMESTAMPTZ NOT NULL, backfill); DTOs/servicios/repositorios de lectura; 19 pruebas nuevas; total 86 con 4.1 (incluye test de logout).
- Documento del Modelo de Diseño del Sistema con paquetes, subsistemas, interfaces y realizaciones de caso de uso.
- Estructura de carpetas de imágenes con 47 diagramas de diseño exportados.
- Actualización de README.md y SPRINTBOARD.md con la documentación cerrada en Sprint 0.
- Reorientación del proyecto a Mely Faciales con catálogo exclusivo de tratamientos faciales.
- Número de WhatsApp confirmado, configurable mediante `MELY_WHATSAPP_NUMERO`, con deep link construido en tiempo de ejecución.
- Los 65 diagramas regenerados para reflejar el nuevo alcance.
- Diagramas de análisis con estereotipos Boundary/Control/Entity, paquete de análisis y colaboraciones con mensajes numerados.
- Arquitectura en capas documentada con diagrama propio; realizaciones de CU-Diseño con flujos alternos mediante bloques `alt`.
- Modelo de despliegue y mecanismos de diseño documentados con dos diagramas propios y tablas de nodos, asignación y mecanismos.
- Modelado de aplicaciones web con mapa de navegación, guía de estilos y realización web de CU-07 mediante estereotipos UML.
- Documentación de diseño separada en cuatro documentos: modelo central, realizaciones de CU, arquitectura y modelado web.
- Patrones de diseño aplicados y modelo relacional documentados con tres diagramas propios.
- Imágenes de diseño reorganizadas en una carpeta por documento; `modelo-de-diseno/` queda limitado a los 5 diagramas del documento 03.
- Modelo de implementación y plan de construcciones documentados con dos diagramas propios.
- Pruebas de caja negra y caja blanca documentadas con un grafo de flujo propio.
- Fundamentos de gestión de proyectos y modelos de mejora de proceso documentados con dos diagramas propios.
- Planificación, integración, monitoreo y control documentados con cuatro diagramas de actividad propios.
- Gestión de la configuración documentada con tres diagramas de actividad propios.
- Buenas prácticas de desarrollo personal documentadas con tres diagramas de actividad propios.
- Buenas prácticas de métodos ágiles documentadas con tres diagramas de actividad propios.
- Fase de prueba consolidada en el documento 11, con gestión de la calidad, estrategia de pruebas, caja negra y caja blanca, y tres diagramas de actividad nuevos.
- Base técnica del backend en la construcción 1: proyecto Maven con Java 25 LTS y Spring Boot 4.1, entidades y enumerados del dominio, repositorios JPA, almacenamiento de medios en disco, esquema PostgreSQL y pruebas unitarias de repositorio con JUnit 5 y Mockito disponible.
- Documentado como previsto para las construcciones 4 y 5 el alcance de tratamientos, precios, contenido «Sobre mí» y foto obligatoria, con `MicroServicio`, la relación N:M `servicio_microservicio`, `Servicio.precio`, `SobreMi` y `Resena.fotoUrl` obligatoria en los documentos 01 a 11 y 15, el README y el SPRINTBOARD.
- Generador de enlaces de WhatsApp (CU-05) con número configurable por entorno, mensaje contextual por servicio y 4 pruebas unitarias JUnit 5; la construcción 2 queda cerrada con 26 pruebas en total.
- Autenticación de administradoras (CU-07) con `AuthService`, `GestionIdentidad`, `Sesion` y `CredencialesInvalidasException`; validación de usuario en `administradoras`, regla de rol `ADMIN` y clave de administración por entorno (`MELY_ADMIN_CLAVE`) sin exponer la clave; 3 pruebas unitarias JUnit 5 con Mockito (29 pruebas en total).
- 12 pruebas nuevas de endurecimiento (6 de almacenamiento, 2 de repositorios, 3 de WhatsApp y 1 de autenticación); 45 pruebas en total en el backend.
- Construcción 4.1 (CU-07 web): login real en `/acceso` con Spring Security (`SecurityConfig`, `AutenticacionMely`, `IntentosAcceso`, `AuthController`), Thymeleaf, `data.sql`, CSRF activo, límite de intentos por IP y panel `/panel` protegido por rol ADMIN; 13 pruebas nuevas (66 en total).

### Changed
- FASE 3 (documentación): README.md, SPRINTBOARD.md, CHANGELOG.md y documentos 04, 10 y 11 alineados al contrato reestructurado (`incluye`, video por servicio, `opciones[]`, precio opcional, `GET /api/servicios` sin tratamientos/microservicios) y al estado real de la SPA pública en ese momento (10 pruebas Vitest; cifra histórica, ver «Alcance cerrado»).
- Construcción 6 (servicios): eliminados el carrusel global de procedimientos, el deep link `?tratamiento=` y los tipos/llamadas de microservicios; el catálogo y el detalle consumen el contrato nuevo de `/api/servicios` y los tests Vitest cubren video, incluye, opciones y precio opcional.
- Documentación de CU-07 web (4.1) alineada con la implementación real (/acceso, /panel, AutenticacionMely, límite de intentos, CSRF) y conteos actualizados a 66 pruebas.
- Alineados los conteos de pruebas y las referencias a Sesion, orden de reseñas y fecha en los documentos 02, 03, 04, 09, 10 y 11, README y SPRINTBOARD.
- Se eliminaron las referencias académicas de la documentación para presentarla como documentación profesional del proyecto.
- Se unificó la metodología del proyecto en Scrum; el modelado UML se usa únicamente como notación de análisis.
- Se aplicó una plantilla visual consistente: metadatos, resumen ejecutivo, índice y pie de documento.
- Se concentró toda la documentación en Sprint 0 y se reprogramó la implementación para Sprint 1.
- Se reclasificaron los artefactos de diseño como parte del Sprint 0.
- Se eliminaron la segunda estilista, sus servicios y los filtros por estilista.
- Se simplificó la interfaz a una sola identidad visual rosa/skincare.
- Se renombró el repositorio a `Mely-Faciales` y se actualizaron los documentos 01, 02 y 03 a la versión 1.1.
- Stack actualizado a Java 25 LTS + Spring Boot 4.1; eliminados Firebase y Firestore del modelo de diseño; nombres de controladores y mensajes alineados con los diagramas.
- Precisados los estados de aplicación del documento 16 y normalizadas las tildes en sus cuatro diagramas de actividad.
- Unificada la terminología de desviación en el documento 16 y separado el conteo actual del progreso del sprintboard.
- Corregida la denominación de los objetivos CMMI CM y la clasificación de las fuentes de diagramas en el documento 17.
- Actualizados los rangos de documentos citados en los documentos 16 y 17 tras incorporar el documento 19.
- Eliminado el documento 12 y adaptados los rangos de documentos citados a 01-18.
- Revisión general de alcance y evidencia: RF-08 y RF-09 pasan a Sprint 1, RNF-05 concreta el honeypot sin CAPTCHA, se añade CP-03-10 y se argumentan la arquitectura, los patrones, la base de datos, el plan de integración y los roles; el modelo global del análisis queda incrustado en el documento 02.
- Alineada la evidencia de pruebas con las construcciones del documento 10 y con la trazabilidad de la construcción 5 del documento 11; precisada la configuración de despliegue prevista en el documento 05.
- Renumerados los documentos 13 a 19 como 12 a 18 para cerrar el hueco dejado por la integración del antiguo documento 12 en el documento 11; el contenido de ese antiguo documento 12 sigue en el 11 y las entradas históricas conservan la numeración vigente en su fecha.
- Corregidos los conteos vigentes: 68 referencias de imagen en el documento 16 y 68 diagramas UML referenciados (18 de análisis y 50 de diseño) en el documento 15.
- Reestructurado el repositorio en `backend/` (proyecto Maven) y `frontend/` (cliente React previsto), con el código Java bajo `backend/src/` y las rutas de fuentes y del build actualizadas en los documentos 09 y 10, el README y el SPRINTBOARD.
- Ajustada la construcción 1: JAR canónico `mely-faciales.jar`, credenciales de base de datos sin valores por defecto con perfil `local`, validación de medios (extensiones, tamaño y cabecera), métodos de dominio para publicar y actualizar contenido, y pruebas ampliadas a 22 casos.
- Adoptada la convención estándar de paquetes Java en `backend/src`: `domain`, `repository`, `infrastructure`, `service`, `controller` y `dto`; documentación, estado de la construcción 1 y cinco diagramas actualizados, con 22 pruebas en verde y sin abrir la construcción 2.
- Ajustado el alcance de la construcción 2 al caso de uso CU-05 y al generador de enlaces; `ServicioService` y `ResenaService` pasan a la construcción 4, y el número real de WhatsApp se configura por entorno sin versionarse en `backend/src`.
- Actualizado el estado documental de las construcciones 1 y 2 en README, documentos 03, 06, 09, 10, 11 y 15, SPRINTBOARD y `package-info.java` de `service`: 26 pruebas en verde, generador de WhatsApp incorporado y paquetes `controller`/`dto` aún pendientes.
- Actualizado el estado documental de la construcción 3 en README, documentos 03, 09, 10, 11 y 15, SPRINTBOARD y `package-info.java` de `service`: autenticación de administradoras incorporada, 33 pruebas en verde y paquetes `controller`/`dto` aún pendientes.
- Ampliada la cobertura de autenticación de administradoras a 7 pruebas unitarias (clave no configurada, usuario/clave en blanco o nulos y rol no ADMIN), con 33 pruebas en total en el backend.
- Actualización de conteos de pruebas en README, SPRINTBOARD y docs 03/09/10/11 por el endurecimiento de las construcciones 1 a 3, y `Sesion` incorporada a la trazabilidad de CU-07.

### Fixed
- Cierre de robustez de las construcciones 1 a 3: borrado limitado a fotos/ y videos/, rechazo de directorio de medios vacío, truncado de nombres largos, validación de MP4 con cajas previas, longitud válida del número de WhatsApp y pruebas de autenticación con usuario recortado y clave Unicode; 8 pruebas nuevas y 53 en total (35 + 8 + 10).
- Guarda de `DiscoMediaStorage.eliminar` para borrar solo archivos regulares bajo `fotos/` y `videos/`; conservación de la extensión en el nombre guardado; validación de cabecera MP4/WebM; normalización del prefijo 00 en WhatsApp; recorte de espacios en el usuario de autenticación; contraseña local parametrizable y `open-in-view` desactivado.
- Corregida la trazabilidad del caso de foto ausente o inválida: RF-04 queda cubierto por `CP-03-05` y `CP-03-09` en los documentos 10 y 11.
- Alineada la descripción del mapa de navegación del documento 06 con el nuevo contenido de Inicio y Catálogo.

### Added (alcance Sprint 1)
- `aee3275` — fotos múltiples por servicio con regla excluyente video o fotos; la portada se deriva de la primera foto.
- `30902e3` — login oculto en `/acceso`, panel protegido y gestión admin de eliminación de reseñas (sin publicar/aprobar/editar reseñas).
- `a29f7ee` — edición segura de reseñas por cinco minutos con token, cubriendo todos los campos.
- `0773c27` — redirect relativo al origen tras el acceso, saneado mediante `volver` o `Referer`.
- `ea6dad2` — tipos de servicio «común» y «con opciones» también en modo edición.
- `5b9bf60` — sincronización de opciones sin borrar las usadas en reseñas; un ID ajeno al servicio responde 400.
- `7b8f8a7` — imágenes de tratamientos y hero versionadas.

### Changed (alcance Sprint 1)
- `977b8ee` — formulario admin sin campos «Orden» ni «Imagen portada»; hasta 10 fotos por servicio en frontend y backend.
- `2b53b39` — campo «Orden» eliminado también de cada opción en el formulario; el orden interno se conserva en el payload.
- Selector «Fotos» / «Video» en el formulario de servicios: solo un medio activo a la vez, con confirmación al cambiarlo en edición.
- `tratamientos.png` integrado con el degradado del hero mediante recorte limpio y fondo transparente; el hero de inicio y `hero-facial.png` permanecen intactos.
- Documentación alineada con el alcance cerrado: sin carrusel global, deep link de tratamientos, «Sobre mí» editable ni portada cargada a mano; los 68 diagramas conservan sus nombres y rutas y el texto distingue el diseño histórico del alcance vigente.

### Alcance cerrado
- Sprint 1 cerrado con construcciones 1, 2, 3, 4.1, 4.2, 5A, 5B y 6 en Done; despliegue pendiente para Sprint 2.
- Servicio = `incluye` **o** `opciones[]`; `orden` interno no editable; sin portada explícita en la UI. Servicio común (`incluye`) = video **o** hasta 10 fotos a nivel de servicio. Servicio con opciones = media optativo solo por opción: **un video o hasta 3 fotos** por opción (excluyentes), sin media general.
- Reseña = 0..3 fotos, una por persona (huella) e IP con `Solo se permite una reseña por persona.`, edición de todos los campos solo 5 minutos con token seguro; admin solo elimina.
- Seguridad: CSRF con `X-XSRF-TOKEN`, login discreto, footer `<a href="/acceso" className="footer-acceso">Mely Faciales</a>`, logout POST `/salir` → 204 y WhatsApp configurable mediante `MELY_WHATSAPP_NUMERO`.
- Menú público cerrado: `Inicio | Servicios | Resultados | Reseñas`; footer exacto `<a href="/acceso" className="footer-acceso">Mely Faciales</a>` intacto.
- Verificación vigente: `mvn -B test` → 236 pruebas JUnit 5; `npm test -- --run` → 54 pruebas Vitest; `npm run build` → OK; `git diff --check` → limpio.

## [0.1.0] - 2026-11-25

- Estructura inicial del repositorio.
- `README.md` con visión, equipo, stack previsto y enlaces.
- `SPRINTBOARD.md` con la planificación Scrum del Sprint 0.
- Documento de extracción de requisitos funcionales y no funcionales.
- Documento del Modelo de Análisis (UML) con referencias a los diagramas.
- 18 diagramas exportados: 1 global, 1 de paquetes, 8 de clases del análisis y 8 de colaboración.

---

*Mely Faciales · Documentación oficial · Sprint 0 · Actualizado: 2026-12-28*
