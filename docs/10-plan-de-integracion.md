# Plan de integración

> **Resumen ejecutivo.** Plan de construcciones para integrar incrementalmente los ocho casos de uso de Mely Faciales en Sprint 1, partiendo de los seis paquetes de implementación de `docs/09-modelo-de-implementacion.md`. Las construcciones 1-3, 4.1, 4.2, 5A, 5B y 6 están completadas; el despliegue queda para Sprint 2.

| Campo | Valor |
|---|---|
| Versión | 1.5 |
| Estado | 1-3, 4.1, 4.2, 5A, 5B y 6 completadas; despliegue pendiente |
| Actualizado | 2026-12-17 |
| Autor | Erin Nodarse |
| Gestión | Scrum |
| Modelado | UML |
| Sprint | 0 |

Navegación: [Modelo de implementación](09-modelo-de-implementacion.md) · [Realizaciones](04-realizaciones-de-caso-de-uso.md) · [Modelo de diseño](03-modelo-de-diseno.md)

## 1. Principio de integración
Integrar es sumar partes manejables en un orden explícito. Cada construcción deja el sistema en estado ejecutable y adiciona solo los componentes necesarios para observar el caso de uso correspondiente. El orden respeta las dependencias de import: primero las capas inferiores y después las que las consumen.

## 2. Casos de uso de la iteración
| Caso de uso | Nombre | Subsistema de diseño |
|---|---|---|
| CU-01 | Consultar catálogo de servicios con opciones | `SubsistemaCatalogo` |
| CU-02 | Ver detalle de servicio con video, incluye y opciones | `SubsistemaCatalogo` |
| CU-03 | Publicar reseña con 0..3 fotos, huella e IP antiabuso | `SubsistemaResenas` + `SubsistemaMedios` |
| CU-04 | Consultar muro de reseñas | `SubsistemaResenas` |
| CU-05 | Contactar por WhatsApp | `SubsistemaIntegraciones` |
| CU-06 | Eliminar reseña | `SubsistemaIdentidad` + `SubsistemaResenas` |
| CU-07 | Iniciar sesión | `SubsistemaIdentidad` |
| CU-08 | Gestionar servicios y opciones (el admin solo elimina reseñas) | `SubsistemaCatalogo` + `SubsistemaMedios` |

## 3. Orden de los paquetes de implementación
| Orden | Paquete | Motivo |
|---|---|---|
| 1 | Domain | No depende de ningún otro paquete de aplicación. |
| 2 | Repository | Necesita las entidades para mapearlas a tablas. |
| 3 | Infrastructure | Aísla el almacenamiento de medios y la configuración. |
| 4 | Service | Consume Domain, Repository e Infrastructure. |
| 5 | DTO | Transporta los datos que expone Controller. |
| 6 | Controller | Consume Service y DTO y expone la API al cliente. |

Los seis paquetes se integran de abajo hacia arriba. La clase ejecutable `MelyFacialesApplication`, en `com.melyfaciales`, ya existe desde la construcción 1 y no se cuenta como paquete. El cliente React se integra al final como componente desplegable del nodo web; no forma parte de los paquetes de implementación del backend.

## 4. Plan de construcciones
| Construcción | Casos de uso | Componentes que se suman | Verificación | Caso de prueba / evidencia |
|---|---|---|---|---|
| 1 | Ninguno (base técnica) | Entidades, enumerados, repositorios, `DiscoMediaStorage`, esquema de PostgreSQL, paquetes `domain`, `repository` e `infrastructure` | Pruebas unitarias de dominio, repositorios y almacenamiento, integradas en el total de 196 de esa etapa (el total vigente se indica en la verificación vigente); solo `mely-faciales.jar` | Sin CP numerado; pruebas JUnit 5 de la construcción 1 |
| 2 | CU-05 | `GeneradorEnlacesWhatsApp` y `WhatsAppLinkGenerator`; el paquete `service` deja de estar vacío | Prueba unitaria del enlace HTTPS con número configurable mediante `MELY_WHATSAPP_NUMERO` y mensaje por servicio | Sin CP numerado; pruebas unitarias del generador integradas en el total de 196 de esa etapa |
| 3 | CU-07 | `GestionIdentidad`, `AuthService`, `Sesion`, `Administradora` y regla de rol `ADMIN` | Inicio de sesión válido e inválido con respuesta esperada | Sin CP numerado; pruebas unitarias de autenticación integradas en el total de 196 de esa etapa |
| 4.1 | CU-07 (web) | `AuthController` (web), `SecurityConfig`, `AutenticacionMely`, `IntentosAcceso`, Thymeleaf (`acceso.html`, `panel.html`), `data.sql` | Login web en `/acceso`, redirección a `/panel`, rechazo de credenciales/bloqueo y protección por rol/CSRF | Pruebas MockMvc de login, CSRF, límite de intentos y guardas API; sin CP numerado |
| 4.2 | CU-01, CU-02, CU-04 | Controladores REST, DTO, `ServicioService`, `ResenaService`, API del catálogo y del muro, `Servicio` con `incluye`, video, `orden` y `opciones[]`, bloque «Sobre mí» | La API responde `GET /api/servicios` como arreglo de servicios activos (sin `sobreMi`, tratamientos ni carrusel), detalle con opciones activas y muro de reseñas; «Sobre mí» es fijo en el frontend. | Done (API lectura): pruebas adaptadas al contrato vigente e integradas en el total de 196 de esa etapa; `GET /api/resenas/{id}` público solo para reseñas PUBLICADAS. |
| 5A (Done) / 5B (Done) | CU-03, CU-06, CU-08 | 5A: `ResenaService.publicar/editar/eliminar`, foto opcional (0..3), huella/IP, token de edición por 5 minutos, CSRF cookie, `POST/PUT/DELETE /api/resenas` y bloqueo persistente de huellas en `resena_huellas_bloqueadas` (V8). 5B: CRUD admin de servicios (multipart `datos` + video o hasta 10 fotos), opciones con ID conservado y eliminación física (`DELETE /api/servicios/{id}`, con reseñas, media y bloqueo de huellas). | 5A: publicar (201/400/404) y eliminar admin (204/404); detalle público de reseña PUBLICADA por id (200/404); 401/403 JSON en `/api/**` con clave `mensaje`; 302 solo en páginas HTML. 5B: admin crea/actualiza/elimina (201/200/204), detalle admin de servicio por id, 400 validación/media/parte faltante/JSON/tipo, 401/403 JSON unificado, 404 inexistente; catálogo público solo activos y detalle público solo opciones activas. | 5A y 5B: pruebas JUnit 5/MockMvc de publicación, antiabuso, edición segura, borrado admin y CRUD de servicios; total de 196 de esa etapa (el total vigente se indica en la verificación vigente). |
| 6 | Los ocho casos de uso | Cliente React con rutas `/`, `/servicios`, `/resultados` y `/resenas` (menú `Inicio | Servicios | Resultados | Reseñas`, ampliado en el incremento «Resultados»); tarjetas de servicio con video, «Incluye», opciones y precio opcional; `npm run build` | `/servicios` consume el arreglo de `GET /api/servicios`, con selector fotos/video y hasta 10 fotos; sin carrusel ni deep link de tratamientos; build y tests Vitest en verde | Done: 36 pruebas Vitest de esa etapa; humo E2E y despliegue de `frontend/dist/` pendientes para Sprint 2 |

Las construcciones 1 a 3, 4.1, 4.2, 5A, 5B y 6 están completadas (196 pruebas JUnit 5 y 36 pruebas Vitest de esa etapa; el total vigente se indica en la verificación vigente). Los incrementos «Resultados» (V7) y «Eliminación definitiva y huella antiabuso» (V8) de Sprint 1 y «Media por opción» (V9) se documentan en `SPRINTBOARD.md`. El despliegue queda pendiente para Sprint 2.

## 5. Criterios de aceptación de la integración
- El resultado de cada construcción es ejecutable y se puede demostrar al final de la iteración.
- La secuencia de construcciones respeta las dependencias `import` del documento 09.
- El enlace de WhatsApp usa `MELY_WHATSAPP_NUMERO` y un mensaje contextual por servicio.
- La reseña admite de 0 a 3 fotos; una cuarta foto devuelve error. Una reseña por persona (huella) e IP, con mensaje `Solo se permite una reseña por persona.`
- La gestión de servicios (con `incluye` **o** `opciones[]`, precio opcional y contenido «Incluye») se realiza sin volver a desplegar: el servicio común admite video **o** hasta 10 fotos, mientras que en los servicios con opciones la media es solo por opción (1 video **o** hasta 3 fotos, excluyentes, sin media general; migración manual `V9__opciones_media.sql`, con `spring.servlet.multipart.max-file-size=20MB` y `max-request-size=100MB` alineados con `MAX_VIDEO=20 MB` y `413` por encima). La baja es física y elimina también reseñas y media, bloqueando las `huella_persona` en `resena_huellas_bloqueadas` (migración manual `V8__resena_huellas_bloqueadas.sql`) para conservar la protección antiabuso. «Sobre mí» es contenido fijo.
- No se incorpora agenda ni citas online: la cita se gestiona manualmente por WhatsApp.
- Los medios se almacenan fuera de la base de datos, en el volumen definido en el modelo de despliegue.

## 6. Trazabilidad
El plan cubre RF-01 a RF-12 y los casos de uso CU-01 a CU-08, y se apoya en los seis paquetes de implementación, el modelo relacional y los patrones documentados en los documentos 07, 08 y 09. La lectura de RF-10, RF-11, RF-12 y de las ampliaciones de RF-03/RF-08 está implementada en 4.2 y reestructurada en 5B/6; la publicación/eliminación de reseñas en 5A; la gestión admin de servicios (CU-08) en 5B; la UI pública con selector de medio en 6.
