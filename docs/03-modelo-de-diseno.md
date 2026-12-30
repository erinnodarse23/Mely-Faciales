# Modelo de Diseño del Sistema

> **Resumen ejecutivo.** El modelo de análisis se transforma en un modelo físico aplicable a Java 25 LTS + Spring Boot 4.1 y React + TypeScript para Mely Faciales. Se definen 4 paquetes de diseño —materializados en seis paquetes de implementación—, 5 subsistemas, 5 interfaces de aplicación, las clases del diseño y 8 realizaciones de caso de uso. El resultado son 50 diagramas de diseño distribuidos entre este documento y los documentos 04, 05, 06, 07, 08, 09, 11, 13, 14, 15, 16, 17 y 18. Sprint 1 está cerrado con 1, 2, 3, 4.1, 4.2, 5A, 5B y 6 Done e incrementos «Resultados» (V7), «Eliminación definitiva y huella antiabuso» (V8) y «Media por opción» (V9): servicios con `incluye` o `opciones[]`, servicio común con video o hasta 10 fotos y servicio con opciones con media solo por opción (1 video o hasta 3 fotos, excluyentes, sin media general), precio opcional, reseñas con foto opcional (0..3) y edición por token de 5 minutos, administración de servicios y SPA pública. Backend 233 pruebas JUnit 5 y frontend 52 pruebas Vitest en verde; despliegue pendiente para Sprint 2.

| Campo | Valor |
|---|---|
| Versión | 2.4 |
| Estado | Aprobado para Sprint 0; Sprint 1 cerrado (1, 2, 3, 4.1, 4.2, 5A, 5B y 6 Done); despliegue pendiente para Sprint 2 |
| Verificación | Backend 233 pruebas JUnit 5 en verde (`mvn -B test`); frontend 52 pruebas Vitest en verde (`npm test -- --run`) y `npm run build` OK |
| Actualizado | 2026-12-21 |
| Autor | Erin Nodarse |
| Gestión | Scrum |
| Modelado | UML |
| Sprint | 0 |

**Índice de secciones:** 1. Contexto · 2. Análisis a diseño · 3. Jerarquía · 3.1 Arquitectura en capas · 4. Paquetes · 5. Subsistemas · 6. Interfaces · 7. Clases del diseño · 8. Trazabilidad · 9. Cobertura · 10. Conclusiones. Consulte también: [Realizaciones de CU](04-realizaciones-de-caso-de-uso.md), [Descripción de la arquitectura](05-descripcion-de-la-arquitectura.md) y [Modelado web](06-modelado-de-aplicaciones-web.md).

## 1. Contexto y objetivos
El diseño modela el sistema y define su arquitectura. La entrada esencial es el Modelo de Análisis ya documentado. Se impone una estructura que debe conservarse durante la implementación.

Objetivos del diseño en este proyecto:
- Profundizar en restricciones no funcionales y tecnológicas: lenguaje Java, Spring Boot, PostgreSQL, React, almacenamiento de medios y concurrencia.
- Crear un punto de partida para la implementación: capturar clases, interfaces y subsistemas individuales.
- Descomponer el trabajo en partes manejables, asignables a módulos independientes del backend y del frontend.

## 2. Del modelo de análisis al modelo de diseño

| Modelo de análisis | Modelo de diseño |
|---|---|
| Conceptual: abstracción del sistema | Físico: plano de implementación |
| Genérico, aplicable a varios diseños | Específico para Java/Spring Boot/React |
| Tres estereotipos: Interfaz, Control, Entidad | Estereotipos técnicos: Controller, Service, Repository, Entity |
| Menos formal | Más formal, con visibilidad y tipos |
| Menos capas | Más capas |
| No necesariamente mantenido durante todo el ciclo | Debe mantenerse durante todo el ciclo |
| Entrada esencial para el diseño | Esquema para la implementación |

## 3. Jerarquía del modelo de diseño
El sistema de diseño se organiza en subsistemas; cada subsistema reúne paquetes, clases, interfaces y realizaciones de caso de uso. Esta jerarquía permite administrar la complejidad sin modificar lo ya desplegado.

### 3.1 Arquitectura en capas
La arquitectura se organiza en cuatro capas y se materializa en seis paquetes de implementación. Una capa solo puede emplear funcionalidades de la misma capa o de capas inferiores; están prohibidas las dependencias ascendentes.

| Capa | Paquete / tecnología | Contenido |
|---|---|---|
| 1. Presentación | React + `com.melyfaciales.controller` y `com.melyfaciales.dto` (Controller/DTO) | Componentes React, `@RestController`, DTO; portada con «Sobre mí» fijo, catálogo, detalle, formulario de reseña y muro; CSRF con `X-XSRF-TOKEN` |
| 2. Lógica de negocio | `com.melyfaciales.service` (Service) | `@Service`, interfaces de aplicación; gestión de servicios, opciones y precios |
| 3. Acceso a datos e infraestructura | `com.melyfaciales.repository` y `com.melyfaciales.infrastructure` (Repository/Infrastructure) | Repositorios JPA, `MediaStorage`, configuración |
| 4. Dominio | `com.melyfaciales.domain` (Domain) | Entidades, enums y reglas; `Servicio.precio` opcional, `ServicioOpcion` con ID estable, `ServicioFoto`, `Resena` con 0..3 fotos, huella/IP y token de edición; `MicroServicio`/`SobreMi` históricos |

![Arquitectura en capas](<images/modelo-de-diseno/capas-diseno.png>)

## 4. Paquetes de diseño e implementación

| Paquete de diseño | Paquete de implementación | Contenido | Responsabilidad |
|---|---|---|---|
| Interfaz | `com.melyfaciales.controller` | Controladores REST | Exponer la API al frontend React |
| Interfaz | `com.melyfaciales.dto` | Objetos de transferencia de la API | Transportar datos entre la API y el cliente |
| Negocio | `com.melyfaciales.service` | Interfaces de aplicación y servicios | Coordinar los casos de uso |
| Infraestructura | `com.melyfaciales.repository` | Repositorios JPA | Persistir y recuperar entidades |
| Infraestructura | `com.melyfaciales.infrastructure` | Almacenamiento de medios y configuración | Aislar detalles técnicos |
| Dominio | `com.melyfaciales.domain` | Entidades, enums y reglas | Representar Mely Faciales |

La implementación usa la convención estándar de Java en inglés. En las construcciones 1 a 3 y 4.1 están implementados `domain`, `repository`, `infrastructure`, en `service` el generador de enlaces de WhatsApp y la autenticación de administradoras, y en `controller` `AuthController` (login web 4.1); `dto.response` incorpora los records de salida de lectura (`ServicioResumenResponse`, `ServicioDetalleResponse`, `ResenaResponse`, etc.) en 4.2 y `dto.request` incorpora `CrearResenaRequest` (escritura de reseñas, 5A). El manejo centralizado de excepciones vive en `controller.advice`, las excepciones de negocio en `service.exception` y las técnicas en `infrastructure.exception`. La clase `MelyFacialesApplication` permanece en `com.melyfaciales`.

El alcance vigente añade a `domain` las entidades `Servicio` (con `incluye` **o** `opciones[]`, video **o** hasta 10 fotos, precio opcional y `orden` interno), `ServicioOpcion` con ID estable, `ServicioFoto` y `Resena` con 0..3 fotos, huella/IP y token de edición de 5 minutos; a `repository`, los repositorios de servicios, opciones y reseñas; y a `service`, `controller` y `dto`, lectura, publicación/edición de reseñas y CRUD admin. «Sobre mí» es contenido fijo del frontend; `SobreMi`, `MicroServicio` y `servicio_microservicio` se conservan en esquema pero no se exponen en la API/UI. Todo lo anterior está implementado y verificado en Sprint 1.

![Paquetes del diseño](<images/modelo-de-diseno/paquetes-diseno.png>)

## 5. Subsistemas de diseño

| Subsistema | Interfaz que proporciona | Contenido principal |
|---|---|---|
| `SubsistemaCatalogo` | `GestionServicios` | ServicioController, ServicioService, repositorios de servicios, opciones y publicaciones; `SobreMiRepository` histórico fuera de la API |
| `SubsistemaResenas` | `GestionResenas` | ResenaController, ResenaService, ResenaRepository, Resena |
| `SubsistemaMedios` | `MediaStorage` | DiscoMediaStorage; sustituible por Object Storage o S3 |
| `SubsistemaIdentidad` | `GestionIdentidad` | AuthController, AuthService, Sesion, Administradora |
| `SubsistemaIntegraciones` | `GeneradorEnlacesWhatsApp` | WhatsAppLinkGenerator |

**Propuesta detallada — SubsistemaResenas.** Proporciona `GestionResenas` al resto del sistema. Contiene el controlador, el servicio, el repositorio y la entidad. Depende de `MediaStorage` del `SubsistemaMedios` para guardar 0..3 fotos opcionales, sin que el controlador conozca detalles de almacenamiento; gestiona la huella/IP y el token de edición de 5 minutos.

**Propuesta detallada — SubsistemaCatalogo (alcance vigente, Done en 5B/6).** Incorpora `Servicio` con `incluye` **o** `opciones[]` embebidas, video **o** hasta 10 fotos, precio opcional y `orden` interno. La lectura se implementó en 4.2; la alta/edición/eliminación física de servicios y la conservación de opciones con ID estable, con 400 «La opción no pertenece al servicio», en 5B; la SPA con «Sobre mí» fijo, en 6. `SobreMi` y `MicroServicio` se conservan en esquema pero no se exponen en la API/UI.

![Subsistema de reseñas](<images/modelo-de-diseno/subsistema-resenas.png>)

## 6. Interfaces de aplicación

| Interfaz | Operaciones principales |
|---|---|
| `GestionServicios` | `listarActivos`, `obtenerDetalle`, `obtenerDetalleAdmin`, `listarServiciosAdmin`, `crearServicio`, `actualizarServicio`, `eliminarServicio` |
| `GestionResenas` | `listarPublicadas`, `obtenerPublicada`, `publicar`, `editar` con token (5 min), `eliminar` (solo admin) |
| `MediaStorage` | `guardarFoto`, `guardarVideo`, `eliminar` |
| `GestionIdentidad` | `autenticar` |
| `GeneradorEnlacesWhatsApp` | `construir(servicio)` |

No son interfaces gráficas: son contratos de aplicación entre subsistemas. La clase que proporciona una interfaz implementa sus operaciones con métodos concretos. `GestionResenas.publicar/editar/eliminar` están implementadas en 5A (fotos opcionales, token de 5 minutos y borrado admin); `GestionServicios` tiene lectura implementada en 4.2 y gestión admin en 5B (CRUD con eliminación física de servicios, reseñas y media y bloqueo persistente de huellas; sin «Sobre mí»).

![Interfaces de aplicación](<images/modelo-de-diseno/interfaces-aplicacion.png>)

## 7. Clases del diseño

| Clase de análisis | Clase de diseño | Estado / implementación vigente |
|---|---|---|
| `CI_CatalogoServicios` | `ServicioController` | `@RestController` en `com.melyfaciales.controller`; DTO en `com.melyfaciales.dto` |
| `CC_GestorServicios` | `ServicioService` | `@Service` que implementa `GestionServicios` en `com.melyfaciales.service` |
| `CE_Servicio` | `Servicio` | `@Entity` JPA en `com.melyfaciales.domain`; `incluye` u `opciones[]`, video o fotos, `precio` opcional y `orden` interno |
| `CE_MicroServicio` | `MicroServicio` | Histórico: conservado en esquema pero no expuesto en la API/UI |
| `CE_SobreMi` | `SobreMi` | Histórico: conservado en esquema pero no expuesto en la API/UI; bloque fijo en la SPA |
| `CI_FormularioReseña` | `ResenaController` | `@RestController` en `com.melyfaciales.controller` |
| `CC_GestorReseñas` | `ResenaService` | `@Service` en `com.melyfaciales.service`; publicar/editar/eliminar con reglas de persona, token y plazo |
| `CE_Reseña` | `Resena` | `@Entity` JPA en `com.melyfaciales.domain`; 0..3 fotos, servicios/opciones, huella/IP y token de edición |
| `CC_GestorMedios` | `DiscoMediaStorage` | Implementación de `MediaStorage` en `com.melyfaciales.infrastructure` |
| `CI_WhatsApp` | `WhatsAppLinkGenerator` | Implementación de `GeneradorEnlacesWhatsApp` en `com.melyfaciales.service`; número configurable mediante `MELY_WHATSAPP_NUMERO` |
| `CE_Administradora` | `Administradora` | `@Entity` JPA en `com.melyfaciales.domain` |

Las clases del diseño especifican visibilidad, atributos, tipos y operaciones con sintaxis del lenguaje elegido. `Servicio.precio` opcional y sus opciones/fotos están implementadas en 4.2 y 5B; la escritura y edición de reseñas con fotos opcionales en 5A; la gestión de catálogo en 5B; la SPA en 6. `MicroServicio` y `SobreMi` son clases históricas: conservadas en esquema pero no expuestas en la API/UI.

![Modelo de diseño global](<images/modelo-de-diseno/modelo-diseno-clases.png>)

## 8. Trazabilidad análisis → diseño → implementación vigente

| CU | Clases del análisis | Clases del diseño |
|---|---|---|
| CU-01 | CI_Portada, CI_CatalogoServicios, CC_GestorServicios, CE_Servicio | ServicioController, GestionServicios, ServicioService, ServicioRepository, Servicio |
| CU-02 | CI_DetalleServicio, CC_GestorServicios, CE_Servicio, CE_Publicacion | ServicioController, ServicioService, PublicacionRepository, Servicio, Publicacion |
| CU-03 | CI_FormularioReseña, CC_GestorReseñas, CC_GestorMedios, CE_Reseña | ResenaController, GestionResenas, ResenaService, MediaStorage, ResenaRepository, Resena |
| CU-04 | CI_MuroReseñas, CC_GestorReseñas, CE_Reseña | ResenaController, ResenaService, ResenaRepository, Resena |
| CU-05 | CI_DetalleServicio, CC_GestorWhatsApp, CI_WhatsApp | GeneradorEnlacesWhatsApp, WhatsAppLinkGenerator |
| CU-06 | CI_PanelAdmin, CC_GestorAutenticación, CC_GestorReseñas, CE_Reseña | AuthController, GestionIdentidad, ResenaController, ResenaService, ResenaRepository |
| CU-07 | CI_Login, CC_GestorAutenticación, CE_Administradora | AuthController, GestionIdentidad, AuthService, Sesion, Administradora |
| CU-08 | CI_PanelAdmin, CC_GestorServicios, CC_GestorMedios, CE_Servicio | ServicioController, ServicioService, MediaStorage, ServicioRepository, ServicioOpcionRepository, Servicio |

Nota: los PNG de trazabilidad histórica incluyen `MicroServicio`, `servicio_microservicio` y `SobreMi`; se conservan en esquema pero no se exponen en la API/UI vigente.

## 9. Cobertura de escenarios
- [x] CU-01: catálogo, «Sobre mí» fijo y estado vacío (sin carrusel vigente)
- [x] CU-02: video o fotos, `incluye` u `opciones[]`; sin fallback a portada cargada ni `?tratamiento=`
- [x] CU-03: 0..3 fotos, validación, huella/IP y edición por token en 5 min
- [x] CU-04: muro con reseñas y estado vacío
- [x] CU-05: número configurable mediante `MELY_WHATSAPP_NUMERO` y mensaje contextual según servicio
- [x] CU-06: sesión válida, confirmación y error al borrar (admin solo elimina)
- [x] CU-07: credenciales válidas e inválidas, login discreto, redirect saneado y logout 204
- [x] CU-08: servicios, opciones con ID estable, precios, video o fotos y error al guardar; sin «Sobre mí»
- Los 8 diagramas de secuencia del diseño incluyen bloques `alt` para los flujos alternos.
- Los 2 diagramas de [Descripción de la arquitectura](05-descripcion-de-la-arquitectura.md) muestran los nodos y la asignación de componentes.
- El [Modelado de aplicaciones web](06-modelado-de-aplicaciones-web.md) aplica los estereotipos web a la realización de CU-07.

## 10. Conclusiones
- El modelo de análisis es conceptual; el modelo de diseño es físico y conserva su estructura como esquema de implementación.
- El diseño especifica visibilidad, tipos y operaciones usando la sintaxis del lenguaje elegido.
- El resultado principal es el modelo de diseño, integrado por clases del diseño, paquetes, subsistemas e interfaces de aplicación.
- La arquitectura en capas garantiza dependencias descendentes entre Controller/DTO, Service, Repository/Infrastructure y Domain.
- La ampliación vigente incorpora `Servicio` con `incluye` o `opciones[]`, video o fotos, `precio` opcional, ID estable de opción y `Resena` con fotos opcionales, huella/IP y token de edición, sin alterar los seis paquetes de implementación. `MicroServicio`, `servicio_microservicio` y `SobreMi` se conservan en esquema pero no se exponen en la API/UI.
- El modelo de despliegue describe los nodos, sus conexiones y la ubicación física de los componentes.
- Los mecanismos de diseño hacen homogénea y controlada la implementación de requisitos comunes.
- El modelado web concreta las páginas cliente, las páginas servidor y los formularios con relaciones `<<Build>>`, `<<submit>>` y `<<redirect>>`.
- Con los 18 diagramas de análisis, el proyecto reúne 68 diagramas UML (50 de diseño).

---

*Mely Faciales · Documentación oficial · Sprint 1 cerrado · Actualizado: 2026-12-21*
