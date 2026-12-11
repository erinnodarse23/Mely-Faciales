# Modelo de implementación

> **Resumen ejecutivo.** Se estructura el modelo de implementación de Mely Faciales a partir del modelo de diseño: seis paquetes de implementación alineados con los paquetes de diseño, sus dependencias de import y los componentes físicos con valor arquitectónico. El plan de construcciones se documenta en `docs/10-plan-de-integracion.md`. La lectura 4.2 está implementada (controller/dto.response/service de catálogo y muro); `dto.request` y la escritura/admin quedan para 4.3+/5.

| Campo | Valor |
|---|---|
| Versión | 1.5 |
| Estado | Aprobado para Sprint 0; construcciones 1-3, 4.1 y lectura 4.2 implementadas; escritura/admin 4.3+/5 pendiente |
| Actualizado | 2026-12-05 |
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

La disciplina se planificó en Sprint 0. En Sprint 1 se implementaron las construcciones 1 a 3, 4.1 y 4.2: entidades de dominio, repositorios JPA, almacenamiento de medios en disco, esquema PostgreSQL, generador de enlaces de WhatsApp, autenticación de administradoras, login web con Spring Security y 95 pruebas en verde (35 de la 1, 8 de la 2, 10 de la 3, 21 de la 4.1 y 21 de la 4.2). La construcción 4.2 cierra la API pública de lectura (catálogo/detalle/muro) y el modelo de datos de lectura (`MicroServicio`, N:M, `Servicio.precio`, `SobreMi`, `Resena.fecha`); 4.3+ y 5-6 siguen pendientes según `SPRINTBOARD.md` y el documento 10.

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

En las construcciones 1 a 3 están implementados `domain`, `repository`, `infrastructure` y, en `service`, el generador de enlaces de WhatsApp y la autenticación de administradoras; `controller` y `dto` contienen únicamente `package-info.java`. La clase ejecutable `MelyFacialesApplication` permanece en `com.melyfaciales`, fuera de los seis paquetes. En las 4.3+/5 se prevén `MicroServicio`, `SobreMi` y `precio` en Domain; `MicroServicioRepository` y `SobreMiRepository` en Repository; y la gestión de servicios, tratamientos, precios y «Sobre mí» en Service, Controller y DTO.

![Estructura del modelo de implementación](<images/modelo-de-implementacion/estructura-modelo-implementacion.png>)

## 3. Ajuste de los paquetes de implementación
| Escenario de ajuste | Decisión para Mely Faciales |
|---|---|
| Equipos de desarrollo | Un solo desarrollador trabaja los seis paquetes de implementación; no se crea un paquete por especialista. |
| Declaraciones de tipos | Los enumerados de estado y tipo de publicación permanecen en Domain, accesibles desde todas las capas. |
| Sistemas legados | WhatsApp es un servicio externo alcanzado por deep link HTTPS; no requiere un paquete de implementación propio. |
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

En Java estas dependencias se expresan con directivas `import`. Todas son unidireccionales, por lo que no hace falta extraer elementos a una capa inferior para romper ciclos. `dto` se separa en `dto.response` (salida, implementado en lectura 4.2) y `dto.request` (entrada, reservado para 4.3/5). Service ya incluye el generador de enlaces y la autenticación; Repository e Infrastructure se compilan desde la construcción 1.

## 5. Elementos de implementación y objetos derivados
| Estereotipo | Elementos | Tratamiento |
|---|---|---|
| `«executable»` | `MelyFacialesApplication.java` | Se muestra: es el punto de arranque de la aplicación. |
| `«file»` | Archivos de `domain`, `repository` e `infrastructure`; seguridad (`SecurityConfig`, `AutenticacionMely`, `IntentosAcceso`); `GeneradorEnlacesWhatsApp.java`, `WhatsAppLinkGenerator.java`, `GestionIdentidad.java`, `Sesion.java`, `CredencialesInvalidasException.java`, `AuthService.java` y `package-info.java` de `service`; `AuthController.java` y `package-info.java` de `controller`; `package-info.java` de `dto`; `application.properties`, `data.sql`, `templates/acceso.html`, `templates/panel.html`; `MicroServicio.java`, `SobreMi.java`, `MicroServicioRepository.java` y `SobreMiRepository.java` | Se agrupan por paquete; no se dibuja un fichero por cada clase del modelo de diseño. |
| `«table»` | `servicios`, `publicaciones`, `resenas`, `administradoras` (construcción 1); `microservicios`, `servicio_microservicio`, `sobre_mi` y `servicios.precio` (implementadas en 4.2 (lectura); gestión en 4.3+/5) | Se muestran porque son artefactos desplegables definidos en `docs/08-diseno-de-la-base-de-datos.md`. |
| Derivados | Ficheros `.class`, JAR de Spring Boot y `frontend/dist/` de Vite | No se muestran: se regeneran desde el código fuente y no aportan información arquitectónica. |

Los ficheros se organizan en seis paquetes de implementación bajo `backend/src/main/java/com/melyfaciales/`: `controller`, `dto`, `service`, `repository`, `infrastructure` y `domain`; la clase ejecutable permanece en `com.melyfaciales`. El cliente React está en `frontend/src/` y los medios subidos en un volumen externo.

![Componentes de implementación](<images/modelo-de-implementacion/componentes-implementacion.png>)

## 6. Vista de implementación de la arquitectura
Esta vista complementa el modelo de despliegue documentado en `docs/05-descripcion-de-la-arquitectura.md` sin modificarlo: indica qué componentes físicos se ubican en el nodo de aplicación, en el nodo de datos y en el volumen de medios.

| Comprobación del modelo | Resultado |
|---|---|
| Cada clase del diseño tiene un fichero fuente correspondiente | Parcial: las construcciones 1 a 3 cubren entidades, repositorios, almacenamiento, el generador de WhatsApp y la autenticación; la construcción 4.1 agrega el login web real de CU-07 (`AuthController`, `SecurityConfig`, `AutenticacionMely`, `IntentosAcceso`, plantillas y `data.sql`); 4.2 agrega Controller/DTO.response/Service de lectura (catálogo/detalle/muro). La escritura/admin (`dto.request`) se incorpora en 4.3+/5. |
| Dependencias de import unidireccionales | Sí, según la sección 4; las previstas se activarán al crear esas clases. |
| Objetos derivados 1:1 excluidos del diagrama | Sí, `.class`, JAR y `frontend/dist/` no se dibujan. |
| Componentes agrupados en directorios por capa | Sí, seis paquetes de implementación más el cliente; la clase ejecutable queda en la raíz `com.melyfaciales`. |
| Ejecutable y tablas visibles | Sí, con estereotipos `«executable»` y `«table»`. |
| Alcance nuevo | Previsto para las 4.3+/5: `MicroServicio`, N:M `servicio_microservicio`, `Servicio.precio`, `SobreMi` y `Resena.fotoUrl` obligatoria; no implementado en las construcciones 1 a 3. |
| Estado de la construcción 1 | 35 pruebas JUnit 5 en verde: 4 de dominio, 12 de repositorios y 19 de almacenamiento; único artefacto `mely-faciales.jar`. |
| Estado de la construcción 2 | 8 pruebas JUnit 5 del generador de WhatsApp en verde; 43 pruebas en total y único artefacto `mely-faciales.jar`. |
| Estado de la construcción 3 | 10 pruebas unitarias JUnit 5 con Mockito de autenticación en verde; 53 pruebas en total y único artefacto `mely-faciales.jar`. |
| Estado de la construcción 4.1 | Login web CU-07 con Spring Security en /acceso (POST autenticado por AutenticacionMely, límite de intentos, /panel protegido por rol ADMIN, CSRF activo, logout). 21 pruebas (14 AccesoWeb + 3 AutenticacionMely + 4 IntentosAcceso); total 95 con 4.2. |

## 7. Conclusión
La estructura de implementación mantiene la arquitectura en capas del diseño, organiza el backend en seis paquetes con la convención estándar de Java en inglés y deja preparado el orden de integración descrito en `docs/10-plan-de-integracion.md`. Las construcciones 1 a 3, 4.1 y 4.2 están cerradas (95 pruebas); 4.3+ y 5-6 permanecen pendientes. La API pública de lectura y el modelo de datos de 4.2 ya están implementados; quedan pendientes la UI cliente, admin/CRUD y la validación backend de foto obligatoria en publicación de reseña (construcción 5).

Nota: la fila única de `sobre_mi` se resolverá en 4.3/5; mientras, `findFirstByOrderByIdAsc()` es determinista por id.
