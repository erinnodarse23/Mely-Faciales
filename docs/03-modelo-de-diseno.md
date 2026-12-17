# Modelo de Diseño del Sistema

> **Resumen ejecutivo.** El modelo de análisis se transforma en un modelo físico aplicable a Java 25 LTS + Spring Boot 4.1 y React + TypeScript para Mely Faciales. Se definen 4 paquetes de diseño —materializados en seis paquetes de implementación—, 5 subsistemas, 5 interfaces de aplicación, las clases del diseño y 8 realizaciones de caso de uso. El resultado son 50 diagramas de diseño distribuidos entre este documento y los documentos 04, 05, 06, 07, 08, 09, 11, 13, 14, 15, 16, 17 y 18. El alcance reestructurado de servicios con `incluye`, video, `opciones[]`, precio opcional, contenido «Sobre mí» y foto obligatoria está implementado en lectura 4.2, escritura de reseñas 5A, CRUD de catálogo 5B y SPA pública 6.

| Campo | Valor |
|---|---|
| Versión | 2.4 |
| Estado | Aprobado para Sprint 0; paquetes alineados en Sprint 1; lectura 4.2 y reseñas 5A implementadas; CRUD catálogo 5B y UI 6 pendientes |
| Actualizado | 2026-12-05 |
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
| 1. Presentación | React + `com.melyfaciales.controller` y `com.melyfaciales.dto` (Controller/DTO) | Componentes React, `@RestController`, DTO; portada con «Sobre mí» fijo, catálogo, detalle y muro de reseñas |
| 2. Lógica de negocio | `com.melyfaciales.service` (Service) | `@Service`, interfaces de aplicación; gestión de servicios, opciones y precios |
| 3. Acceso a datos e infraestructura | `com.melyfaciales.repository` y `com.melyfaciales.infrastructure` (Repository/Infrastructure) | Repositorios JPA, `MediaStorage`, configuración |
| 4. Dominio | `com.melyfaciales.domain` (Domain) | Entidades, enums y reglas; `Servicio.precio`, `MicroServicio`, `SobreMi` y foto obligatoria de `Resena` |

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

El alcance reestructurado añade a `domain` las entidades `Servicio` (con `incluye`, video, `orden` y precio opcional), `ServicioOpcion` y `SobreMi`, y la obligatoriedad de `Resena.fotoUrl`; a `repository`, los repositorios de servicios y `SobreMiRepository`; y a `service`, `controller` y `dto.response`, la lectura de servicios con opciones y precios. «Sobre mí» es contenido fijo del frontend; la entidad y el repositorio se conservan en el modelo sin participar en la API. La lectura está implementada en 4.2, la escritura de reseñas (foto obligatoria) en 5A y la gestión de catálogo y la SPA en 5B/6.

![Paquetes del diseño](<images/modelo-de-diseno/paquetes-diseno.png>)

## 5. Subsistemas de diseño

| Subsistema | Interfaz que proporciona | Contenido principal |
|---|---|---|
| `SubsistemaCatalogo` | `GestionServicios` | ServicioController, ServicioService, repositorios de servicios (con `opciones[]`) y publicaciones; `SobreMiRepository` conservado fuera de la API |
| `SubsistemaResenas` | `GestionResenas` | ResenaController, ResenaService, ResenaRepository, Resena |
| `SubsistemaMedios` | `MediaStorage` | DiscoMediaStorage; sustituible por Object Storage o S3 |
| `SubsistemaIdentidad` | `GestionIdentidad` | AuthController, AuthService, Sesion, Administradora |
| `SubsistemaIntegraciones` | `GeneradorEnlacesWhatsApp` | WhatsAppLinkGenerator |

**Propuesta detallada — SubsistemaResenas.** Proporciona `GestionResenas` al resto del sistema. Contiene el controlador, el servicio, el repositorio y la entidad. Depende de `MediaStorage` del `SubsistemaMedios` para guardar la foto obligatoria, sin que el controlador conozca detalles de almacenamiento.

**Propuesta detallada - SubsistemaCatalogo (ampliación implementada en 4.2, lectura).** Incorpora `Servicio` con `incluye`, video, `opciones[]` embebidas y precio opcional, además de la entidad `SobreMi` conservada en el modelo. La lectura está implementada en 4.2; la alta/edición/baja de servicios y opciones y el precio opcional en 5B, y la SPA con «Sobre mí» fijo en 6. Forma parte de las construcciones 4, 5 y 6.

![Subsistema de reseñas](<images/modelo-de-diseno/subsistema-resenas.png>)

## 6. Interfaces de aplicación

| Interfaz | Operaciones principales |
|---|---|
| `GestionServicios` | `listarActivos`, `obtenerDetalle`, `obtenerDetalleAdmin`, `listarServiciosAdmin`, `crearServicio`, `actualizarServicio`, `desactivarServicio` |
| `GestionResenas` | `publicar`, `listarPublicadas`, `eliminar` |
| `MediaStorage` | `guardarFoto`, `guardarVideo`, `eliminar` |
| `GestionIdentidad` | `autenticar` |
| `GeneradorEnlacesWhatsApp` | `construir(servicio)` |

No son interfaces gráficas: son contratos de aplicación entre subsistemas. La clase que proporciona una interfaz implementa sus operaciones con métodos concretos. `GestionResenas.publicar/eliminar` están implementadas en 5A (foto obligatoria y borrado admin); `GestionServicios` tiene lectura implementada en 4.2 y gestión admin implementada en 5B (CRUD/baja lógica/Sobre mí).

![Interfaces de aplicación](<images/modelo-de-diseno/interfaces-aplicacion.png>)

## 7. Clases del diseño

| Clase de análisis | Clase de diseño | Implementación implementada en 4.2 (lectura) |
|---|---|---|
| `CI_CatalogoServicios` | `ServicioController` | `@RestController` en `com.melyfaciales.controller`; DTO en `com.melyfaciales.dto` |
| `CC_GestorServicios` | `ServicioService` | `@Service` que implementa `GestionServicios` en `com.melyfaciales.service` |
| `CE_Servicio` | `Servicio` | `@Entity` JPA con tipos Java en `com.melyfaciales.domain`; incluye `precio` |
| `CE_MicroServicio` | `MicroServicio` | `@Entity` JPA en `com.melyfaciales.domain`; nombre, descripción breve, micro-video, orden y activo |
| `CE_SobreMi` | `SobreMi` | `@Entity` JPA en `com.melyfaciales.domain`; dirección, frase y foto opcional |
| `CI_FormularioReseña` | `ResenaController` | `@RestController` en `com.melyfaciales.controller` |
| `CC_GestorReseñas` | `ResenaService` | `@Service` en `com.melyfaciales.service` |
| `CE_Reseña` | `Resena` | `@Entity` JPA en `com.melyfaciales.domain`; `fotoUrl` obligatoria |
| `CC_GestorMedios` | `DiscoMediaStorage` | Implementación de `MediaStorage` en `com.melyfaciales.infrastructure` |
| `CI_WhatsApp` | `WhatsAppLinkGenerator` | Implementación de `GeneradorEnlacesWhatsApp` en `com.melyfaciales.service` |
| `CE_Administradora` | `Administradora` | `@Entity` JPA en `com.melyfaciales.domain` |

Las clases del diseño especifican visibilidad, atributos, tipos y operaciones con sintaxis del lenguaje elegido. `MicroServicio`, `SobreMi`, `Servicio.precio` y la foto obligatoria de `Resena` tienen lectura implementada en 4.2; la escritura de reseñas con foto está implementada en 5A; la gestión de catálogo está implementada en 5B.

![Modelo de diseño global](<images/modelo-de-diseno/modelo-diseno-clases.png>)

## 8. Trazabilidad análisis → diseño → implementación implementada en 4.2 (lectura)

| CU | Clases del análisis | Clases del diseño |
|---|---|---|
| CU-01 | CI_Portada, CI_CatalogoServicios, CC_GestorServicios, CE_Servicio, CE_MicroServicio, CE_SobreMi | ServicioController, GestionServicios, ServicioService, ServicioRepository, MicroServicioRepository, SobreMiRepository, Servicio, MicroServicio, SobreMi |
| CU-02 | CI_DetalleServicio, CC_GestorServicios, CE_Servicio, CE_MicroServicio, CE_Publicacion | ServicioController, ServicioService, PublicacionRepository, MicroServicioRepository, Servicio, MicroServicio, Publicacion |
| CU-03 | CI_FormularioReseña, CC_GestorReseñas, CC_GestorMedios, CE_Reseña | ResenaController, GestionResenas, ResenaService, MediaStorage, ResenaRepository, Resena |
| CU-04 | CI_MuroReseñas, CC_GestorReseñas, CE_Reseña | ResenaController, ResenaService, ResenaRepository, Resena |
| CU-05 | CI_DetalleServicio, CC_GestorWhatsApp, CI_WhatsApp | GeneradorEnlacesWhatsApp, WhatsAppLinkGenerator |
| CU-06 | CI_PanelAdmin, CC_GestorAutenticación, CC_GestorReseñas, CE_Reseña | AuthController, GestionIdentidad, ResenaController, ResenaService, ResenaRepository |
| CU-07 | CI_Login, CC_GestorAutenticación, CE_Administradora | AuthController, GestionIdentidad, AuthService, Sesion, Administradora |
| CU-08 | CI_PanelAdmin, CC_GestorServicios, CC_GestorMedios, CE_Servicio, CE_MicroServicio, CE_SobreMi | ServicioController, ServicioService, MediaStorage, ServicioRepository, MicroServicioRepository, SobreMiRepository, Servicio, MicroServicio, SobreMi |

## 9. Cobertura de escenarios
- [x] CU-01: catálogo, «Sobre mí», carrusel de tratamientos y estado vacío
- [x] CU-02: video disponible, fallback a imagen, con tratamientos y sin tratamientos
- [x] CU-03: foto obligatoria, foto ausente o inválida y validación
- [x] CU-04: muro con reseñas y estado vacío
- [x] CU-05: número único y mensaje contextual según servicio
- [x] CU-06: sesión válida, confirmación y error al borrar
- [x] CU-07: credenciales válidas e inválidas
- [x] CU-08: servicios, tratamientos, precios, «Sobre mí», video y error al guardar
- Los 8 diagramas de secuencia del diseño incluyen bloques `alt` para los flujos alternos.
- Los 2 diagramas de [Descripción de la arquitectura](05-descripcion-de-la-arquitectura.md) muestran los nodos y la asignación de componentes.
- El [Modelado de aplicaciones web](06-modelado-de-aplicaciones-web.md) aplica los estereotipos web a la realización de CU-07.

## 10. Conclusiones
- El modelo de análisis es conceptual; el modelo de diseño es físico y conserva su estructura como esquema de implementación.
- El diseño especifica visibilidad, tipos y operaciones usando la sintaxis del lenguaje elegido.
- El resultado principal es el modelo de diseño, integrado por clases del diseño, paquetes, subsistemas e interfaces de aplicación.
- La arquitectura en capas garantiza dependencias descendentes entre Controller/DTO, Service, Repository/Infrastructure y Domain.
- La ampliación implementada en 4.2 (lectura) incorpora `MicroServicio`, la relación N:M con `Servicio`, `precio`, `SobreMi` y la foto obligatoria de `Resena`, sin alterar los seis paquetes de implementación.
- El modelo de despliegue describe los nodos, sus conexiones y la ubicación física de los componentes.
- Los mecanismos de diseño hacen homogénea y controlada la implementación de requisitos comunes.
- El modelado web concreta las páginas cliente, las páginas servidor y los formularios con relaciones `<<Build>>`, `<<submit>>` y `<<redirect>>`.
- Con los 18 diagramas de análisis, el proyecto reúne 68 diagramas UML (50 de diseño).

---

*Mely Faciales · Documentación oficial · Sprint 0 · Actualizado: 2026-12-05*
