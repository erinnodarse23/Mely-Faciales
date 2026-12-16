# Realizaciones de caso de uso — Diseño

> **Resumen ejecutivo.** 8 realizaciones de caso de uso del diseño de Mely Faciales. 4.1 (CU-07), 4.2 (CU-01/CU-02/CU-04 lectura), 5A (CU-03/CU-06 publicar/eliminar reseña con foto) y 5B (CU-08 gestión de catálogo/Sobre mí) implementadas; la UI queda para 6.

| Campo | Valor |
|---|---|
| Versión | 1.1 |
| Estado | 4.1, 4.2, 5A y 5B implementadas; UI pendiente (6) |
| Actualizado | 2026-12-16 |
| Autor | Erin Nodarse |
| Gestión | Scrum |
| Modelado | UML |
| Sprint | 0 |

← [Modelo de diseño](03-modelo-de-diseno.md) · [Arquitectura](05-descripcion-de-la-arquitectura.md) · [Modelado web](06-modelado-de-aplicaciones-web.md)

## 1. Realizaciones de caso de uso — Diseño

### CU-01 Consultar catálogo de servicios (implementado en 4.2)
`ServicioController` expone `GET /api/servicios`; `ServicioService` delega en `ServicioRepository` y convierte entidades en DTO. La portada muestra «Sobre mí» como primer bloque y el carrusel de tratamientos activos ordenados por `orden`; el servicio grande es desplegable y muestra sus tratamientos asociados. Implementado en 4.2 (lectura).

**Subsistema:** `SubsistemaCatalogo` · **Interfaz:** `GestionServicios`
- Clases: ![Clases CU-01](<images/realizaciones-de-caso-de-uso/CU-01-clases-diseno.png>)
- Colaboración: ![Colaboración CU-01](<images/realizaciones-de-caso-de-uso/CU-01-colaboracion-diseno.png>)
- Mensajes: 1. GET /api/servicios · 2. listarSobreMi() · 3. findFirstByOrderByIdAsc() · 4. listarActivos() · 5. findByActivoTrue() · 6. listarTratamientosActivos() · 7. findByActivoTrueOrderByOrdenAsc() · alt hay servicios y tratamientos activos: contenido, listas, DTO, 200 OK · else sin servicios activos: Próximamente.

### CU-02 Consultar detalle del servicio (implementado en 4.2)
Incluye `Publicacion` como fuente del micro-video o la imagen de portada; si no hay video, se devuelve `imagenUrl`. El DTO incorpora `precio` y los tratamientos asociados por la relación N:M `servicio_microservicio`; el servicio se muestra desplegable. Implementado en 4.2 (lectura).

**Subsistema:** `SubsistemaCatalogo` · **Interfaz:** `GestionServicios`
- Clases: ![Clases CU-02](<images/realizaciones-de-caso-de-uso/CU-02-clases-diseno.png>)
- Colaboración: ![Colaboración CU-02](<images/realizaciones-de-caso-de-uso/CU-02-colaboracion-diseno.png>)
- Mensajes: 1. GET /api/servicios/{id} · 2. obtenerDetalle(id) · 3. findById(id) · 4. findByServicioIdOrderByIdAsc(id) · 5. getMicroservicios() · alt hay video y tratamientos: DTO con precio, videoUrl y tratamientos, 200 OK · else sin video: DTO con imagenUrl · else sin tratamientos: DTO sin lista de tratamientos.

### CU-03 - Publicar reseña (implementado en 5A)
`ResenaService` usa `MediaStorage` antes de persistir; la reseña nace con `estado=PUBLICADA`. La foto es obligatoria porque no hay registro de usuarios; una foto ausente o inválida devuelve error. Implementado en 5A (API escritura, 201/400/404).

**Subsistema:** `SubsistemaResenas` + `SubsistemaMedios` · **Interfaz:** `GestionResenas` + `MediaStorage`
- Clases: ![Clases CU-03](<images/realizaciones-de-caso-de-uso/CU-03-clases-diseno.png>)
- Colaboración: ![Colaboración CU-03](<images/realizaciones-de-caso-de-uso/CU-03-colaboracion-diseno.png>)
- Mensajes: 1. POST /api/resenas (multipart datos+foto, CSRF cookie) · 2. publicar(datos,foto) · alt datos/foto válidos y servicio activo: guardarFoto(foto) y fotoUrl; guardar(Resena), DTO, 201 Created · else foto ausente o inválida: 400 Bad Request · else datos inválidos: 400 Bad Request · else servicio inexistente/inactivo: 404.

### CU-04 Consultar muro de reseñas (implementado en 4.2)
Filtra por `EstadoResena.PUBLICADA`.

**Subsistema:** `SubsistemaResenas` · **Interfaz:** `GestionResenas`
- Clases: ![Clases CU-04](<images/realizaciones-de-caso-de-uso/CU-04-clases-diseno.png>)
- Colaboración: ![Colaboración CU-04](<images/realizaciones-de-caso-de-uso/CU-04-colaboracion-diseno.png>)
- Mensajes: 1. GET /api/resenas → 2. ResenaService.listarPublicadas() → 3. ResenaRepository.findByEstadoOrderByFechaDescIdDesc(PUBLICADA) → 4. mostrarResenas (fecha DESC, id DESC). Detalle: GET /api/resenas/{id} → ResenaService.obtenerPublicada(id) → 200 si PUBLICADA, 404 JSON con `mensaje` si no existe o no está publicada.

### CU-05 — Contactar por WhatsApp
`WhatsAppLinkGenerator` construye el deep link con el número único de Mely y mensaje contextual según el servicio.

**Subsistema:** `SubsistemaIntegraciones` · **Interfaz:** `GeneradorEnlacesWhatsApp`
- Clases: ![Clases CU-05](<images/realizaciones-de-caso-de-uso/CU-05-clases-diseno.png>)
- Colaboración: ![Colaboración CU-05](<images/realizaciones-de-caso-de-uso/CU-05-colaboracion-diseno.png>)
- Mensajes: 1. Pulsar CTA · 2. construir(servicio) · alt WhatsApp disponible: URL y abrir conversación · else sin WhatsApp: copiar +5355795510.

### CU-06 - Eliminar reseña (implementado en 5A)
Requiere sesión ADMIN; el borrado se confirma antes de llamar al repositorio. Implementado en 5A (DELETE admin): 204 al eliminar, 404 si no existe; 401/403 JSON con clave `mensaje` en `/api/**` (sin sesión / sesión no ADMIN, respectivamente); 302 solo en páginas HTML.

**Subsistema:** `SubsistemaIdentidad` + `SubsistemaResenas` · **Interfaz:** `GestionIdentidad` + `GestionResenas`
- Clases: ![Clases CU-06](<images/realizaciones-de-caso-de-uso/CU-06-clases-diseno.png>)
- Colaboración: ![Colaboración CU-06](<images/realizaciones-de-caso-de-uso/CU-06-colaboracion-diseno.png>)
- Mensajes: 1. credenciales · alt credenciales válidas: Sesion ADMIN, seleccionar reseña, alt confirmación aceptada: confirmar, DELETE /api/resenas/{id} (CSRF), eliminar, deleteById, 204 No Content y muro actualizado; else cancelación: operación cancelada · else credenciales inválidas/no autenticado: 401/403 · else reseña inexistente: 404.

### CU-07 — Iniciar sesión
`AuthController` (web) muestra `/acceso` y delega el POST a Spring Security; `AutenticacionMely` (`AuthenticationProvider`) aplica límite de intentos por IP (`IntentosAcceso`) y llama a `GestionIdentidad`/`AuthService.autenticar(usuarioFijo, clave)`. Si es válido crea `UsernamePasswordAuthenticationToken` con `ROLE_ADMIN` y redirige a `/panel`; si no, redirige a `/acceso?error` con mensaje genérico.

**Subsistema:** `SubsistemaIdentidad` · **Interfaz:** `GestionIdentidad`
- Clases: ![Clases CU-07](<images/realizaciones-de-caso-de-uso/CU-07-clases-diseno.png>)
- Colaboración: ![Colaboración CU-07](<images/realizaciones-de-caso-de-uso/CU-07-colaboracion-diseno.png>)
- Mensajes: 1. GET /acceso → 2. formulario (usuario fijo oculto + clave) → 3. POST /acceso → 4. AutenticacionMely.authenticate → 5. IntentosAcceso.comprobar/registrarFallo → 6. AuthService.autenticar(usuario fijo, clave) → alt credenciales válidas: token ROLE_ADMIN, 302 /panel → else inválidas o bloqueadas: 302 /acceso?error (mensaje genérico). Logout: POST /salir (CSRF) → 302 /acceso?salir.

### CU-08 — Gestionar servicios, tratamientos, precios y contenido «Sobre mí» (implementado en 5B)
Permite dar de alta, editar y dar de baja lógica servicios y tratamientos, cambiar precios y editar «Sobre mí» sin volver a desplegar; el video se sube vía `MediaStorage`. La baja es lógica (`activo = false`) para no perder reseñas por la FK RESTRICT. Implementado en 5B: CRUD admin con multipart (`datos` + imagen/video/foto opcional según caso), validación, 401/403 JSON con clave `mensaje` en `/api/**` y 404 si no existe; `GET /api/admin/microservicios/{id}` devuelve el detalle y fija el `Location` del POST.

**Subsistema:** `SubsistemaCatalogo` + `SubsistemaMedios` · **Interfaz:** `GestionServicios` + `MediaStorage`
- Clases: ![Clases CU-08](<images/realizaciones-de-caso-de-uso/CU-08-clases-diseno.png>)
- Colaboración: ![Colaboración CU-08](<images/realizaciones-de-caso-de-uso/CU-08-colaboracion-diseno.png>)
- Mensajes: 1. Gestionar contenido · 2. POST/PUT/DELETE /api/servicios (ADMIN+CSRF) · 3. POST/PUT/DELETE /api/microservicios (ADMIN+CSRF), GET /api/admin/microservicios/{id} · 4. PUT/GET admin /api/sobre-mi · 5. actualizar · alt contenido válido: imagen/video opcional reemplaza la anterior (eliminación best-effort tras commit), si no se envía se conserva; guardar, DTO, 200/201 (o 204 en baja lógica) y contenido actualizado · else validación/media/parte faltante/JSON inválido: 400 · else no autenticado/no ADMIN: 401/403 JSON con `mensaje` · else no existe: 404. La baja usa `activo = false`; el catálogo público solo lista activos.

