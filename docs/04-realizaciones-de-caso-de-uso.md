# Realizaciones de caso de uso — Diseño

> **Resumen ejecutivo.** 8 realizaciones de caso de uso del diseño de Mely Faciales. Sprint 1 cerrado: 4.1 (CU-07), 4.2 (CU-01/CU-02/CU-04 lectura), 5A (CU-03 publicar/editar reseña y CU-06 eliminación admin), 5B (CU-08 CRUD de servicios y opciones) y 6 (SPA pública) Done e incrementos «Resultados» (V7), «Eliminación definitiva y huella antiabuso» (V8) y «Media por opción» (V9); despliegue pendiente para Sprint 2. Backend 233 pruebas JUnit 5 y frontend 52 pruebas Vitest en verde. Los PNG conservan carrusel/tratamientos y «Sobre mí» editable como historia: `MicroServicio`/`servicio_microservicio` y `sobre_mi` se conservan en esquema pero no se exponen en la API/UI vigente.

| Campo | Valor |
|---|---|
| Versión | 1.1 |
| Estado | Sprint 1 cerrado (1, 2, 3, 4.1, 4.2, 5A, 5B y 6 Done); despliegue pendiente para Sprint 2 |
| Verificación | Backend 233 pruebas JUnit 5 en verde (`mvn -B test`); frontend 52 pruebas Vitest en verde (`npm test -- --run`) y `npm run build` OK |
| Actualizado | 2026-12-21 |
| Autor | Erin Nodarse |
| Gestión | Scrum |
| Modelado | UML |
| Sprint | 0 |

← [Modelo de diseño](03-modelo-de-diseno.md) · [Arquitectura](05-descripcion-de-la-arquitectura.md) · [Modelado web](06-modelado-de-aplicaciones-web.md)

## 1. Realizaciones de caso de uso — Diseño

### CU-01 Consultar catálogo de servicios (implementado en 4.2)
`ServicioController` expone `GET /api/servicios`; `ServicioService` delega en `ServicioRepository` y convierte entidades en DTO. La respuesta es un arreglo de servicios activos, sin `sobreMi`: `/servicios` presenta tarjetas ordenadas por `orden` interno con video **o** hasta 10 fotos (portada derivada de la primera foto), y «Incluye» **o** `opciones[]`, nunca ambos. La portada muestra «Sobre mí» como contenido fijo del frontend. No hay carrusel global de tratamientos ni deep link `?tratamiento=`. Implementado en 4.2 (lectura) y adaptado en 6 (UI).

**Subsistema:** `SubsistemaCatalogo` · **Interfaz:** `GestionServicios`
- Clases: ![Clases CU-01](<images/realizaciones-de-caso-de-uso/CU-01-clases-diseno.png>)
- Colaboración: ![Colaboración CU-01](<images/realizaciones-de-caso-de-uso/CU-01-colaboracion-diseno.png>)
- Mensajes: 1. GET /api/servicios · 2. listarActivos() · 3. findByActivoTrueOrderByOrdenAsc() · alt hay servicios activos: arreglo de DTO (nombre, descripción, `incluye` o `opciones[]`, precio opcional, video o fotoUrls, `orden` interno, activo), 200 OK · else sin servicios activos: arreglo vacío, 200 OK.

### CU-02 Consultar detalle del servicio (implementado en 4.2)
El detalle público expone `incluye` o `opciones[]` (solo activas, ordenadas; ID estable), `precio` opcional, `imagenUrl` derivada de la primera foto, `videoUrl` propio, `fotoUrls` hasta 10, `orden` interno y `activo`; `Publicacion` se conserva como galería. No hay imagen de portada cargada por admin, fallback a tratamientos N:M ni deep link `?tratamiento=`. Un ID de opción ajeno al servicio responde 400 «La opción no pertenece al servicio». Implementado en 4.2 (lectura) y adaptado en 6 (UI).

**Subsistema:** `SubsistemaCatalogo` · **Interfaz:** `GestionServicios`
- Clases: ![Clases CU-02](<images/realizaciones-de-caso-de-uso/CU-02-clases-diseno.png>)
- Colaboración: ![Colaboración CU-02](<images/realizaciones-de-caso-de-uso/CU-02-colaboracion-diseno.png>)
- Mensajes: 1. GET /api/servicios/{id} · 2. obtenerDetalle(id) · 3. findById(id) · 4. getOpciones() de la entidad, filtradas por `activo` y ordenadas por `orden`/ID estable · alt servicio activo: DTO con `incluye` o `opciones[]`, precio opcional, imagenUrl derivada de la primera foto, videoUrl propio o fotoUrls, 200 OK · else inexistente/inactivo: 404 JSON con `mensaje`.

### CU-03 - Publicar y editar reseña (implementado en 5A/6)
`ResenaService` usa `MediaStorage` para guardar 0..3 fotos opcionales; la reseña nace con `estado=PUBLICADA`. Admite varias servicios y opciones por reseña, una reseña por persona (huella) e IP con el mensaje exacto «Solo se permite una reseña por persona.», y edición de TODOS los campos solo durante 5 minutos desde la publicación mediante token seguro (hash guardado). El admin no publica ni edita reseñas.

**Subsistema:** `SubsistemaResenas` + `SubsistemaMedios` · **Interfaz:** `GestionResenas` + `MediaStorage`
- Clases: ![Clases CU-03](<images/realizaciones-de-caso-de-uso/CU-03-clases-diseno.png>)
- Colaboración: ![Colaboración CU-03](<images/realizaciones-de-caso-de-uso/CU-03-colaboracion-diseno.png>)
- Mensajes (el PNG conserva la foto obligatoria histórica): 1. POST /api/resenas (multipart datos + 0..3 fotos, CSRF `X-XSRF-TOKEN`) · 2. publicar(datos,fotos,ip) · alt datos/fotos válidos, selecciones activas y persona/IP no repetidos: guardarFotos(), registrar huella/IP, configurar token y `editable_hasta`, guardar(Resena), DTO con token, 201 Created · else huella/IP repetida: 400/429 «Solo se permite una reseña por persona.» · else foto inválida o >3, datos inválidos u opción ajena: 400 Bad Request · else servicio inexistente/inactivo: 404. Edición: PUT /api/resenas/{id} con token, plazo de 5 min y validación equivalente.

### CU-04 Consultar muro de reseñas (implementado en 4.2)
Filtra por `EstadoResena.PUBLICADA`.

**Subsistema:** `SubsistemaResenas` · **Interfaz:** `GestionResenas`
- Clases: ![Clases CU-04](<images/realizaciones-de-caso-de-uso/CU-04-clases-diseno.png>)
- Colaboración: ![Colaboración CU-04](<images/realizaciones-de-caso-de-uso/CU-04-colaboracion-diseno.png>)
- Mensajes: 1. GET /api/resenas → 2. ResenaService.listarPublicadas() → 3. ResenaRepository.findByEstadoOrderByFechaDescIdDesc(PUBLICADA) → 4. mostrarResenas (fecha DESC, id DESC). Detalle: GET /api/resenas/{id} → ResenaService.obtenerPublicada(id) → 200 si PUBLICADA, 404 JSON con `mensaje` si no existe o no está publicada.

### CU-05 — Contactar por WhatsApp
`WhatsAppLinkGenerator` construye el deep link HTTPS con el número configurable mediante `MELY_WHATSAPP_NUMERO` y un mensaje contextual según el servicio; no se versionan números literales.

**Subsistema:** `SubsistemaIntegraciones` · **Interfaz:** `GeneradorEnlacesWhatsApp`
- Clases: ![Clases CU-05](<images/realizaciones-de-caso-de-uso/CU-05-clases-diseno.png>)
- Colaboración: ![Colaboración CU-05](<images/realizaciones-de-caso-de-uso/CU-05-colaboracion-diseno.png>)
- Mensajes: 1. Pulsar CTA · 2. construir(servicio) · alt WhatsApp disponible: URL y abrir conversación · else sin WhatsApp: copiar el número configurado en `MELY_WHATSAPP_NUMERO`.

### CU-06 - Eliminar reseña (implementado en 5A)
Requiere sesión ADMIN; el borrado se confirma antes de llamar al repositorio. El admin NO publica, aprueba ni edita reseñas. Implementado en 5A (DELETE admin con CSRF `X-XSRF-TOKEN`): 204 al eliminar, 404 si no existe; 401/403 JSON con clave `mensaje` en `/api/**` (sin sesión / sesión no ADMIN, respectivamente); 302 solo en páginas HTML.

**Subsistema:** `SubsistemaIdentidad` + `SubsistemaResenas` · **Interfaz:** `GestionIdentidad` + `GestionResenas`
- Clases: ![Clases CU-06](<images/realizaciones-de-caso-de-uso/CU-06-clases-diseno.png>)
- Colaboración: ![Colaboración CU-06](<images/realizaciones-de-caso-de-uso/CU-06-colaboracion-diseno.png>)
- Mensajes: 1. credenciales · alt credenciales válidas: Sesion ADMIN, seleccionar reseña, alt confirmación aceptada: confirmar, DELETE /api/resenas/{id} (CSRF), eliminar, deleteById, 204 No Content y muro actualizado; else cancelación: operación cancelada · else credenciales inválidas/no autenticado: 401/403 · else reseña inexistente: 404.

### CU-07 — Iniciar sesión
`AuthController` (web) muestra `/acceso`, un login discreto sin usuario visible, y delega el POST a Spring Security; el footer incluye exactamente `<a href="/acceso" className="footer-acceso">Mely Faciales</a>`. `AutenticacionMely` (`AuthenticationProvider`) aplica límite de intentos por IP (`IntentosAcceso`) y llama a `GestionIdentidad`/`AuthService.autenticar(usuarioFijo, clave)` con credenciales por variables `MELY_*` (sin valores reales). Si es válido crea `UsernamePasswordAuthenticationToken` con `ROLE_ADMIN` y redirige a un destino relativo al origen, saneado mediante `volver` o `Referer`, hacia `/panel`; si no, redirige a `/acceso?error` con mensaje genérico y conserva `volver` saneado. CSRF activo en POST/PUT/DELETE.

**Subsistema:** `SubsistemaIdentidad` · **Interfaz:** `GestionIdentidad`
- Clases: ![Clases CU-07](<images/realizaciones-de-caso-de-uso/CU-07-clases-diseno.png>)
- Colaboración: ![Colaboración CU-07](<images/realizaciones-de-caso-de-uso/CU-07-colaboracion-diseno.png>)
- Mensajes: 1. GET /acceso → 2. formulario solo con clave (usuario fijo no visible) → 3. POST /acceso con CSRF → 4. AutenticacionMely.authenticate → 5. IntentosAcceso.comprobar/registrarFallo → 6. AuthService.autenticar(usuario fijo, clave) → alt credenciales válidas: token ROLE_ADMIN y redirect relativo saneado vía `volver` o `Referer` → /panel → else inválidas o bloqueadas: redirect relativo a /acceso?error (mensaje genérico). Logout: POST /salir (CSRF) → 204.

### CU-08 — Gestionar servicios, opciones y precios (implementado en 5B)
Permite dar de alta, editar y eliminar definitivamente servicios, definir sus opciones embebidas con ID estable y cambiar el precio opcional sin volver a desplegar. Tipos «Servicio común» (`incluye`) y «Servicio con opciones» (`opciones[]`), nunca ambos; video **o** hasta 10 fotos, nunca ambos; `orden` es interno y no se edita en la UI. No se edita «Sobre mí» desde admin. La baja es física: `ServicioService` elimina primero las reseñas y sus fotos y registra sus `huella_persona` en `resena_huellas_bloqueadas` antes de borrar el servicio (liberando la FK `ON DELETE RESTRICT`); quitar/desactivar una opción conserva su fila e ID. Implementado en 5B: CRUD admin con multipart (`datos` + imagen/video/fotos opcionales), validación con 400 «La opción no pertenece al servicio», 401/403 JSON con clave `mensaje` en `/api/**` y 404 si no existe; `GET /api/admin/servicios/{id}` devuelve el detalle y fija el `Location` del POST.

**Subsistema:** `SubsistemaCatalogo` + `SubsistemaMedios` · **Interfaz:** `GestionServicios` + `MediaStorage`
- Clases: ![Clases CU-08](<images/realizaciones-de-caso-de-uso/CU-08-clases-diseno.png>)
- Colaboración: ![Colaboración CU-08](<images/realizaciones-de-caso-de-uso/CU-08-colaboracion-diseno.png>)
- Mensajes (el PNG conserva «Sobre mí» y tratamientos históricos): 1. Gestionar contenido en `/panel` · 2. POST/PUT/DELETE /api/servicios (ADMIN + CSRF `X-XSRF-TOKEN`) con `datos` (nombre, descripción, `incluye` **o** `opciones[]` con IDs estables, precio opcional, activo; `orden` interno), `video` **o** hasta 10 fotos · 3. GET admin /api/admin/servicios y /api/admin/servicios/{id} · 4. actualizar · alt contenido válido: medios opcionales reemplazan los anteriores (eliminación best-effort tras commit), si no se envían se conservan; guardar, DTO, 200/201 (o 204 en eliminación definitiva) y catálogo actualizado · else validación/media/parte faltante/JSON inválido u opción ajena: 400 con «La opción no pertenece al servicio» cuando aplica · else no autenticado/no ADMIN: 401/403 JSON con `mensaje` · else no existe: 404. La baja elimina la fila y la media del servicio, sus reseñas y sus huellas bloqueadas; el catálogo público sigue filtrando `activo=true` y el detalle público solo opciones activas. No existen endpoints de microservicios ni de «Sobre mí» en la API vigente.

