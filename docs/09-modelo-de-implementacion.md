# Modelo de implementación

> **Resumen ejecutivo.** Se estructura el modelo de implementación de Mely Faciales a partir del modelo de diseño: seis paquetes de implementación alineados con los paquetes de diseño, sus dependencias de import y los componentes físicos con valor arquitectónico. El plan de construcciones se documenta en `docs/10-plan-de-integracion.md`. La lectura 4.2, la escritura segura de reseñas (5A), la gestión admin de servicios (5B), la SPA (6) y la sección `/resultados` están implementadas; Sprint 1 cerró con 196 pruebas JUnit 5 y 36 pruebas Vitest en verde (cifras de esa etapa; el total vigente se indica en `README.md`).

| Campo | Valor |
|---|---|
| Versión | 1.5 |
| Estado | Sprint 1 cerrado; construcciones 1-3, 4.1, 4.2, 5A, 5B y 6 completadas; despliegue pendiente para Sprint 2 |
| Actualizado | 2026-12-21 |
| Autor | Erin Nodarse |
| Gestión | Scrum |
| Modelado | UML |
| Sprint | 0 |

Navegación: [Modelo de diseño](03-modelo-de-diseno.md) · [Arquitectura](05-descripcion-de-la-arquitectura.md) · [Plan de integración](10-plan-de-integracion.md)

## 1. Actividades y artefactos
| Actividad | Entrada principal | Salida principal | Responsable |
|---|---|---|---|
| Estructurar el modelo de implementación | Modelo de diseño y modelo de despliegue | Modelo de implementación, paquetes de implementación y vista de implementación de la arquitectura | Arquitecto |
| Planificar la integración | Modelo de implementación y casos de uso de la iteración | Plan de construcciones | Integrador |
| Implementar componentes | Elementos del modelo de diseño | Componentes con pruebas unitarias | Desarrollador (Sprint 1) |
| Integrar cada paquete | Componentes implementados | Paquete integrado y probado | Integrador |
| Integrar el sistema | Paquetes integrados | Sistema ejecutable | Integrador |

Las construcciones 5B y 6 están cerradas; el despliegue se planifica para Sprint 2.

## 2. Estructura del modelo de implementación
Un paquete de implementación es el análogo físico de un paquete de diseño, no de un subsistema de diseño: agrupa componentes para poder integrarlos y probarlos por separado. Por eso los cinco subsistemas de diseño (`SubsistemaCatalogo`, `SubsistemaResenas`, `SubsistemaMedios`, `SubsistemaIdentidad` y `SubsistemaIntegraciones`) permanecen como agrupaciones lógicas multcapa y no se replican como paquetes de implementación. La implementación se organiza en seis paquetes: `controller`, `dto`, `service`, `repository`, `infrastructure` y `domain`.

| Paquete de diseño | Paquete de implementación | Componentes principales |
|---|---|---|
| Interfaz | Controller (`com.melyfaciales.controller`) | Controladores REST |
| Interfaz | DTO (`com.melyfaciales.dto`) | Objetos de transferencia de la API |
| Negocio | Service (`com.melyfaciales.service`) | Servicios de aplicación y generador de enlaces de WhatsApp |
| Infraestructura | Repository (`com.melyfaciales.repository`) | Repositorios JPA |
| Infraestructura | Infrastructure (`com.melyfaciales.infrastructure`) | Almacenamiento de medios y configuración |
| Dominio | Domain (`com.melyfaciales.domain`) | Entidades, enumerados y reglas de negocio |

En las construcciones 1 a 3 están implementados `domain`, `repository`, `infrastructure` y, en `service`, el generador de enlaces de WhatsApp y la autenticación de administradoras; `controller` y `dto` contenían únicamente `package-info.java`. La clase ejecutable `MelyFacialesApplication` permanece en `com.melyfaciales`, fuera de los paquetes de implementación. En 4.2 se añadieron `Servicio` con `incluye`, video, `opciones[]` y precio opcional, y `SobreMi` en Domain; los repositorios de servicios y `SobreMiRepository` en Repository; y la lectura de catálogo/muro en Service, Controller y DTO. En 5A se añadió la escritura de reseñas (publicar/eliminar) con `CrearResenaRequest` en `dto.request`; la gestión admin de servicios, opciones y precio opcional (CU-08) está implementada en 5B y la SPA con «Sobre mí» fijo en 6; las opciones se sincronizan sin borrar las usadas en reseñas y el orden interno no se muestra en el formulario.

![Estructura del modelo de implementación](<images/modelo-de-implementacion/estructura-modelo-implementacion.png>)

## 3. Ajuste de los paquetes de implementación
| Escenario de ajuste | Decisión para Mely Faciales |
|---|---|
| Equipos de desarrollo | Un solo desarrollador trabaja los seis paquetes de implementación; no se crea un paquete por especialista. |
| Declaraciones de tipos | Los enumerados de estado y tipo de publicación permanecen en Domain, accesibles desde todas las capas. |
| Sistemas legados | WhatsApp es un servicio externo alcanzado por enlace HTTPS configurable mediante `MELY_WHATSAPP_NUMERO`; no requiere un paquete de implementación propio. |
| Dependencias circulares | No existen: los imports fluyen de Controller a Service y DTO.response, de Service a Domain, Repository, Infrastructure y DTO.response, y de Repository a Domain. |

## 4. Dependencias de import
| Origen | Destino | Motivo |
|---|---|---|
| Controller | DTO | Los controladores transportan datos de la API con DTO. |
| Controller | Service | Los controladores invocan los servicios de aplicación. |
| Service | Domain | Los servicios aplican reglas y manipulan entidades. |
| Service | Repository | Los servicios persisten y recuperan entidades mediante repositorios. |
| Service | Infrastructure | Los servicios usan el almacenamiento de medios. |
| Repository | Domain | Los repositorios persisten entidades del dominio. |

En Java estas dependencias se expresan con directivas `import`. Todas son unidireccionales, por lo que no hace falta extraer elementos a una capa inferior para romper ciclos. `dto` se separa en `dto.response` (salida, implementado en lectura 4.2) y `dto.request` (entrada, presente desde 5A con `CrearResenaRequest`). Service ya incluye el generador de enlaces, la autenticación y la gestión de reseñas (5A); Repository e Infrastructure se compilan desde la construcción 1.

## 5. Elementos de implementación y objetos derivados
| Estereotipo | Elementos | Tratamiento |
|---|---|---|
| `«executable»` | `MelyFacialesApplication.java` | Se muestra: es el punto de arranque de la aplicación. |
| `«file»` | Archivos de `domain`, `repository` e `infrastructure`; seguridad (`SecurityConfig`, `AutenticacionMely`, `IntentosAcceso`); `GeneradorEnlacesWhatsApp.java`, `WhatsAppLinkGenerator.java`, `GestionIdentidad.java`, `Sesion.java`, `AuthService.java` y `package-info.java` de `service`; `service/exception/CredencialesInvalidasException.java`; `AuthController.java` y `package-info.java` de `controller`; `controller/advice/ApiExceptionHandler.java`; `infrastructure/exception/MediaInvalidoException.java`; `package-info.java` de `dto`; `application.properties`, `data.sql`, `templates/acceso.html`, `templates/panel.html`; `SobreMi.java` y `SobreMiRepository.java` (`MicroServicio` y `MicroServicioRepository` se conservan como historia en esquema, sin exposición en API/UI) | Se agrupan por paquete; no se dibuja un fichero por cada clase del modelo de diseño. |
| `«table»` | `servicios`, `publicaciones`, `resenas`, `administradoras` (construcción 1); `sobre_mi`, `servicios.precio`, `servicio_opciones`, `servicio_fotos`, `resena_servicios` y `resena_opciones`; `resultado_casos` y `resultado_sesiones` (migración manual `V7__resultado_casos.sql`); `resena_fotos` y `resena_huellas_bloqueadas` (migración manual `V8__resena_huellas_bloqueadas.sql`); `servicio_opciones.video_url` y `opcion_fotos` (migración manual `V9__opciones_media.sql`); `microservicios` y `servicio_microservicio` se conservan en esquema, sin exposición en API/UI | Se muestran porque son artefactos desplegables definidos en `docs/08-diseno-de-la-base-de-datos.md`. |
| Derivados | Ficheros `.class`, JAR de Spring Boot y `frontend/dist/` de Vite | No se muestran: se regeneran desde el código fuente y no aportan información arquitectónica. |

Los ficheros se organizan en paquetes de implementación bajo `backend/src/main/java/com/melyfaciales/`: `controller` (con `advice`), `dto` (con `request` y `response`), `service` (con `exception`), `repository`, `infrastructure` (con `exception` y `security`) y `domain`; la clase ejecutable permanece en `com.melyfaciales`. El cliente React está en `frontend/src/` y los medios subidos en un volumen externo.

![Componentes de implementación](<images/modelo-de-implementacion/componentes-implementacion.png>)

## 6. Vista de implementación de la arquitectura
Esta vista complementa el modelo de despliegue documentado en `docs/05-descripcion-de-la-arquitectura.md` sin modificarlo: indica qué componentes físicos se ubican en el nodo de aplicación, en el nodo de datos y en el volumen de medios.

| Comprobación del modelo | Resultado |
|---|---|
| Cada clase del diseño tiene un fichero fuente correspondiente | Parcial: 1-3 cubren dominio/repos/storage/WhatsApp/auth; 4.1 agrega login web CU-07; 4.2 agrega lectura (catálogo/detalle/muro); 5A agrega publicar/eliminar reseña con foto (`dto.request`, CSRF cookie). CRUD/admin de servicios (5B), selector fotos/video, hasta 10 fotos, edición segura de reseñas y UI 6 están implementados. |
| Dependencias de import unidireccionales | Sí, según la sección 4; las previstas se activarán al crear esas clases. |
| Objetos derivados 1:1 excluidos del diagrama | Sí, `.class`, JAR y `frontend/dist/` no se dibujan. |
| Componentes agrupados en directorios por capa | Sí, paquetes de implementación y sus subpaquetes técnicos más el cliente; la clase ejecutable queda en la raíz `com.melyfaciales`. |
| Ejecutable y tablas visibles | Sí, con estereotipos `«executable»` y `«table»`. |
| Alcance vigente | Servicio común = video o hasta 10 fotos; servicio con `opciones[]` = media solo por opción (1 video o hasta 3 fotos, excluyentes, sin media general; V9), con `max-file-size=20MB` y `max-request-size=100MB` alineados con `MAX_VIDEO=20 MB`; `incluye` **o** `opciones[]`; orden interno no editable; sección `/resultados` (V7), eliminación física de servicios/resultados con bloque persistente de huellas (V8) y media por opción (V9); `MicroServicio` y `sobre_mi` conservados en esquema, no expuestos en API/UI. |
| Estado de la construcción 1 | 35 pruebas JUnit 5 en verde: 4 de dominio, 12 de repositorios y 19 de almacenamiento; único artefacto `mely-faciales.jar`. |
| Estado de la construcción 2 | 8 pruebas JUnit 5 del generador de WhatsApp en verde; 43 pruebas en total y único artefacto `mely-faciales.jar`. |
| Estado de la construcción 3 | 10 pruebas unitarias JUnit 5 con Mockito de autenticación en verde; 53 pruebas en total y único artefacto `mely-faciales.jar`. |
| Estado de la construcción 4.1 | Login web CU-07 con Spring Security en `/acceso`, `/panel` protegido por rol `ADMIN`, CSRF activo, límite de intentos, logout POST `/salir` → 204 y redirect relativo al origen. Pruebas integradas en el total de 196 de esa etapa (el total vigente se indica en la verificación vigente). |

## 7. Conclusión
La UI cliente, el CRUD/admin de servicios, la sección `/resultados` y la eliminación definitiva con huella antiabuso están implementados; queda pendiente el despliegue de Sprint 2.

Nota: la fila única de `sobre_mi` se conserva en esquema, pero no se expone ni se edita desde la API o la UI; el contenido de «Sobre mí» es fijo en el frontend.
