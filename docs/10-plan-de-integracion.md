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
| CU-03 | Publicar reseña con foto obligatoria | `SubsistemaResenas` + `SubsistemaMedios` |
| CU-04 | Consultar muro de reseñas | `SubsistemaResenas` |
| CU-05 | Contactar por WhatsApp | `SubsistemaIntegraciones` |
| CU-06 | Eliminar reseña | `SubsistemaIdentidad` + `SubsistemaResenas` |
| CU-07 | Iniciar sesión | `SubsistemaIdentidad` |
| CU-08 | Gestionar servicios, opciones, precios y «Sobre mí» | `SubsistemaCatalogo` + `SubsistemaMedios` |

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
| 1 | Ninguno (base técnica) | Entidades, enumerados, repositorios, `DiscoMediaStorage`, esquema de PostgreSQL, paquetes `domain`, `repository` e `infrastructure` y 35 pruebas | 35 pruebas unitarias: 4 de dominio, 12 de repositorios y 19 de almacenamiento; solo `mely-faciales.jar` | Sin CP numerado; pruebas JUnit 5 de la construcción 1 |
| 2 | CU-05 | `GeneradorEnlacesWhatsApp` y `WhatsAppLinkGenerator`; el paquete `service` deja de estar vacío | Prueba unitaria del deep link con el número configurado por entorno y mensaje por servicio | Sin CP numerado; 8 pruebas unitarias del generador con JUnit 5 (enlace válido, normalización, número nulo o sin dígitos, número implausible, prefijo 00, acentos, número ausente y servicio inválido) |
| 3 | CU-07 | `GestionIdentidad`, `AuthService`, `Sesion`, `Administradora` y regla de rol `ADMIN` | Inicio de sesión válido e inválido con respuesta esperada | Sin CP numerado; 10 pruebas unitarias de inicio de sesión válido, usuario con espacios, usuario recortado verificado, clave incorrecta, usuario inexistente, clave no configurada, usuario en blanco/nulo, clave en blanco/nula, clave Unicode y rol nulo con JUnit 5 |
| 4.1 | CU-07 (web) | `AuthController` (web), `SecurityConfig`, `AutenticacionMely`, `IntentosAcceso`, Thymeleaf (`acceso.html`, `panel.html`), `data.sql` | Login web en `/acceso`, redirección a `/panel`, rechazo de credenciales/bloqueo y protección por rol/CSRF | 21 pruebas JUnit 5/MockMvc (4 IntentosAcceso, 3 AutenticacionMely, 14 AccesoWeb, incluye logout/sesión/CSRF y guardas API); sin CP numerado |
| 4.2 | CU-01, CU-02, CU-04 | Controladores REST, DTO, `ServicioService`, `ResenaService`, API del catálogo y del muro, `Servicio` con `incluye`, video, `orden` y `opciones[]`, bloque «Sobre mí» | La API responde catálogo `{ sobreMi, servicios }`, detalle con opciones activas, muro de reseñas y contenido «Sobre mí» | Done (API lectura): 21 pruebas JUnit 5 de 4.2 en el total acumulado (dominio/repositorio/servicio/controlador), adaptadas al contrato reestructurado; GET /api/resenas/{id} público para reseñas PUBLICADAS. UI cliente en 6. |
| 5A (Done) / 5B (Done) | CU-03, CU-06, CU-08 | 5A: `ResenaService.publicar/eliminar`, foto obligatoria, CSRF cookie, `POST/DELETE /api/resenas`, manejo JSON 401/403 en `/api/**`. 5B: CRUD admin de servicios/Sobre mí (multipart `datos` + imagen/video/foto opcional), opciones embebidas, baja lógica (`activo=false`), upsert Sobre mí, `MediaStorage`. | 5A: publicar (201/400/404) y eliminar admin (204/404); detalle público de reseña PUBLICADA por id (200/404); 401/403 JSON en `/api/**` con clave `mensaje`; 302 solo en páginas HTML. 5B: admin crea/actualiza/desactiva (201/200/204), detalle admin de servicio por id, 400 validación/media/parte faltante/JSON/tipo, 401/403 JSON unificado, 404 inexistente; catálogo público solo activos y detalle público solo opciones activas. | 5A: 18 pruebas JUnit 5 (15 ResenaEscrituraTest + 3 ResenaServiceTest). 5B: 21 pruebas MockMvc (CatalogoAdminTest) + ajustes de contrato y ServicioServiceTest; total 136. |
| 6 | Los ocho casos de uso | Cliente React con rutas `/`, `/servicios` y `/resenas`; tarjetas de servicio con video, «Incluye», opciones y precio opcional; `npm run build` | `/servicios` consume `{ sobreMi, servicios }` sin carrusel ni deep link de tratamientos; build y tests Vitest en verde | Done: 2 archivos y 10 pruebas Vitest; humo E2E y despliegue de `frontend/dist/` pendientes para Sprint 2 |

Las construcciones 1 a 3, 4.1, 4.2, 5A, 5B y 6 están completadas (136 pruebas JUnit 5 y 10 pruebas Vitest). El despliegue queda pendiente.

## 5. Criterios de aceptación de la integración
- El resultado de cada construcción es ejecutable y se puede demostrar al final de la iteración.
- La secuencia de construcciones respeta las dependencias `import` del documento 09.
- El enlace de WhatsApp usa el número real y un mensaje contextual por servicio.
- La foto de la reseña es obligatoria y una foto ausente o inválida devuelve error.
- La gestión de servicios (con opciones, precio opcional, imagen y video), «Sobre mí» y el contenido «Incluye» se realiza sin volver a desplegar; la baja de servicios es lógica (`activo = false`) para conservar sus reseñas.
- No se incorpora agenda ni citas online: la cita se gestiona manualmente por WhatsApp.
- Los medios se almacenan fuera de la base de datos, en el volumen definido en el modelo de despliegue.

## 6. Trazabilidad
El plan cubre RF-01 a RF-12 y los casos de uso CU-01 a CU-08, y se apoya en los seis paquetes de implementación, el modelo relacional y los patrones documentados en los documentos 07, 08 y 09. La lectura de RF-10, RF-11, RF-12 y de las ampliaciones de RF-03/RF-08 está implementada en 4.2 y reestructurada en 5B/6; la publicación/eliminación de reseñas en 5A; la gestión de catálogo y Sobre mí (CU-08) en 5B; la UI pública en 6.
