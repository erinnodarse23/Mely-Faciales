# Realizaciones de caso de uso — Diseño

> **Resumen ejecutivo.** 8 realizaciones de caso de uso del diseño de Mely Faciales y 16 diagramas referenciados desde `images/modelo-de-diseno/`. El alcance nuevo de tratamientos, precios, contenido «Sobre mí» y foto obligatoria se marca como previsto para las construcciones 4 y 5.

| Campo | Valor |
|---|---|
| Versión | 1.1 |
| Estado | Aprobado para Sprint 0; alcance nuevo previsto para las construcciones 4 y 5 |
| Actualizado | 2026-12-03 |
| Autor | Erin Nodarse |
| Gestión | Scrum |
| Modelado | UML |
| Sprint | 0 |

← [Modelo de diseño](03-modelo-de-diseno.md) · [Arquitectura](05-descripcion-de-la-arquitectura.md) · [Modelado web](06-modelado-de-aplicaciones-web.md)

## 1. Realizaciones de caso de uso — Diseño

### CU-01 — Consultar catálogo de servicios y tratamientos
`ServicioController` expone `GET /api/servicios`; `ServicioService` delega en `ServicioRepository` y convierte entidades en DTO. La portada muestra «Sobre mí» como primer bloque y el carrusel de tratamientos activos ordenados por `orden`; el servicio grande es desplegable y muestra sus tratamientos asociados. Alcance previsto para la construcción 4.

**Subsistema:** `SubsistemaCatalogo` · **Interfaz:** `GestionServicios`
- Clases: ![Clases CU-01](<images/realizaciones-de-caso-de-uso/CU-01-clases-diseno.png>)
- Colaboración: ![Colaboración CU-01](<images/realizaciones-de-caso-de-uso/CU-01-colaboracion-diseno.png>)
- Mensajes: 1. GET /api/servicios · 2. listarSobreMi() · 3. findFirst() · 4. listarActivos() · 5. findByActivoTrue() · 6. listarTratamientos() · 7. findByActivoTrueOrderByOrdenAsc() · alt hay servicios y tratamientos activos: contenido, listas, DTO, 200 OK · else sin servicios activos: Próximamente.

### CU-02 — Ver detalle de servicio
Incluye `Publicacion` como fuente del micro-video o la imagen de portada; si no hay video, se devuelve `imagenUrl`. El DTO incorpora `precio` y los tratamientos asociados por la relación N:M `servicio_microservicio`; el servicio se muestra desplegable. Alcance previsto para la construcción 4.

**Subsistema:** `SubsistemaCatalogo` · **Interfaz:** `GestionServicios`
- Clases: ![Clases CU-02](<images/realizaciones-de-caso-de-uso/CU-02-clases-diseno.png>)
- Colaboración: ![Colaboración CU-02](<images/realizaciones-de-caso-de-uso/CU-02-colaboracion-diseno.png>)
- Mensajes: 1. GET /api/servicios/{id} · 2. obtenerDetalle(id) · 3. findById(id) · 4. findByServicio(id) · 5. findTratamientosByServicio(id) · alt hay video y tratamientos: DTO con precio, videoUrl y tratamientos, 200 OK · else sin video: DTO con imagenUrl · else sin tratamientos: DTO sin lista de tratamientos.

### CU-03 — Publicar reseña
`ResenaService` usa `MediaStorage` antes de persistir; la reseña nace con `estado=PUBLICADA`. La foto es obligatoria porque no hay registro de usuarios; una foto ausente o inválida devuelve error. Alcance previsto para la construcción 5.

**Subsistema:** `SubsistemaResenas` + `SubsistemaMedios` · **Interfaz:** `GestionResenas` + `MediaStorage`
- Clases: ![Clases CU-03](<images/realizaciones-de-caso-de-uso/CU-03-clases-diseno.png>)
- Colaboración: ![Colaboración CU-03](<images/realizaciones-de-caso-de-uso/CU-03-colaboracion-diseno.png>)
- Mensajes: 1. POST /api/resenas · 2. publicar(datos) · alt datos válidos: validar; alt foto presente y válida: guardarFoto(foto) y fotoUrl; guardar(Resena), DTO, 201 Created · else foto ausente o inválida: 400 Bad Request · else datos inválidos: 400 Bad Request.

### CU-04 — Consultar muro de reseñas
Filtra por `EstadoResena.PUBLICADA`.

**Subsistema:** `SubsistemaResenas` · **Interfaz:** `GestionResenas`
- Clases: ![Clases CU-04](<images/realizaciones-de-caso-de-uso/CU-04-clases-diseno.png>)
- Colaboración: ![Colaboración CU-04](<images/realizaciones-de-caso-de-uso/CU-04-colaboracion-diseno.png>)
- Mensajes: 1. GET /api/resenas · 2. listarPublicadas() · 3. findByEstadoOrderByIdDesc(PUBLICADA) (orden por identificador; el orden cronológico llega con la fecha en la construcción 4) · alt hay reseñas publicadas: entidades, DTO, 200 OK · else muro vacío: Sé la primera en opinar.

### CU-05 — Contactar por WhatsApp
`WhatsAppLinkGenerator` construye el deep link con el número único de Mely y mensaje contextual según el servicio.

**Subsistema:** `SubsistemaIntegraciones` · **Interfaz:** `GeneradorEnlacesWhatsApp`
- Clases: ![Clases CU-05](<images/realizaciones-de-caso-de-uso/CU-05-clases-diseno.png>)
- Colaboración: ![Colaboración CU-05](<images/realizaciones-de-caso-de-uso/CU-05-colaboracion-diseno.png>)
- Mensajes: 1. Pulsar CTA · 2. construir(servicio) · alt WhatsApp disponible: URL y abrir conversación · else sin WhatsApp: copiar +5355795510.

### CU-06 — Eliminar reseña
Requiere sesión ADMIN; el borrado se confirma antes de llamar al repositorio.

**Subsistema:** `SubsistemaIdentidad` + `SubsistemaResenas` · **Interfaz:** `GestionIdentidad` + `GestionResenas`
- Clases: ![Clases CU-06](<images/realizaciones-de-caso-de-uso/CU-06-clases-diseno.png>)
- Colaboración: ![Colaboración CU-06](<images/realizaciones-de-caso-de-uso/CU-06-colaboracion-diseno.png>)
- Mensajes: 1. credenciales · alt credenciales válidas: Sesion ADMIN, seleccionar reseña, alt confirmación aceptada: confirmar, DELETE, eliminar, deleteById, 204 No Content y muro actualizado; else cancelación: operación cancelada · else credenciales inválidas: 401 Unauthorized.

### CU-07 — Iniciar sesión
`AuthController` (web) muestra `/acceso` y delega el POST a Spring Security; `AutenticacionMely` (`AuthenticationProvider`) aplica límite de intentos por IP (`IntentosAcceso`) y llama a `GestionIdentidad`/`AuthService.autenticar(usuarioFijo, clave)`. Si es válido crea `UsernamePasswordAuthenticationToken` con `ROLE_ADMIN` y redirige a `/panel`; si no, redirige a `/acceso?error` con mensaje genérico.

**Subsistema:** `SubsistemaIdentidad` · **Interfaz:** `GestionIdentidad`
- Clases: ![Clases CU-07](<images/realizaciones-de-caso-de-uso/CU-07-clases-diseno.png>)
- Colaboración: ![Colaboración CU-07](<images/realizaciones-de-caso-de-uso/CU-07-colaboracion-diseno.png>)
- Mensajes: 1. GET /acceso → 2. formulario (usuario fijo oculto + clave) → 3. POST /acceso → 4. AutenticacionMely.authenticate → 5. IntentosAcceso.comprobar/registrarFallo → 6. AuthService.autenticar(usuario fijo, clave) → alt credenciales válidas: token ROLE_ADMIN, 302 /panel → else inválidas o bloqueadas: 302 /acceso?error (mensaje genérico). Logout: POST /salir (CSRF) → 302 /acceso?salir.

### CU-08 — Gestionar servicios, tratamientos, precios y contenido «Sobre mí»
Permite dar de alta, editar y dar de baja lógica servicios y tratamientos, cambiar precios y editar «Sobre mí» sin volver a desplegar; el video se sube vía `MediaStorage`. La baja de un servicio es lógica (`activo = false`) para no perder reseñas por la FK RESTRICT. Alcance previsto para la construcción 5.

**Subsistema:** `SubsistemaCatalogo` + `SubsistemaMedios` · **Interfaz:** `GestionServicios` + `MediaStorage`
- Clases: ![Clases CU-08](<images/realizaciones-de-caso-de-uso/CU-08-clases-diseno.png>)
- Colaboración: ![Colaboración CU-08](<images/realizaciones-de-caso-de-uso/CU-08-colaboracion-diseno.png>)
- Mensajes: 1. Gestionar contenido · 2. POST/PUT /api/servicios · 3. POST/PUT /api/microservicios · 4. PUT /api/sobre-mi · 5. actualizar · alt contenido válido: alt con video: guardarVideo(opcional) y videoUrl, else solo texto: mantener video anterior; guardar(servicio o microservicio), DTO, 200 OK y contenido actualizado · else error al guardar: 500. La baja de servicio usa DELETE lógico con `activo = false`.

