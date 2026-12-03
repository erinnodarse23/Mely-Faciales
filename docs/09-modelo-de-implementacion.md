# Modelo de implementación

> **Resumen ejecutivo.** Se estructura el modelo de implementación de Mely Faciales a partir del modelo de diseño: seis paquetes de implementación alineados con los paquetes de diseño, sus dependencias de import y los componentes físicos con valor arquitectónico. El plan de construcciones se documenta en `docs/10-plan-de-integracion.md`.

| Campo | Valor |
|---|---|
| Versión | 1.0 |
| Estado | Aprobado para Sprint 0; construcción 1 implementada en Sprint 1 |
| Actualizado | 2026-12-03 |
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

La disciplina se planificó en Sprint 0. En Sprint 1 se implementó la construcción 1: entidades de dominio, repositorios JPA, almacenamiento de medios en disco, esquema PostgreSQL y 22 pruebas unitarias en verde. Las construcciones 2 a 6 siguen pendientes según la planificación registrada en `SPRINTBOARD.md` y el documento 10.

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

En la construcción 1 están implementados `domain`, `repository` e `infrastructure`; `controller`, `service` y `dto` contienen únicamente `package-info.java`. La clase ejecutable `MelyFacialesApplication` permanece en `com.melyfaciales`, fuera de los seis paquetes.

![Estructura del modelo de implementación](<images/modelo-de-implementacion/estructura-modelo-implementacion.png>)

## 3. Ajuste de los paquetes de implementación
| Escenario de ajuste | Decisión para Mely Faciales |
|---|---|
| Equipos de desarrollo | Un solo desarrollador trabaja los seis paquetes de implementación; no se crea un paquete por especialista. |
| Declaraciones de tipos | Los enumerados de estado y tipo de publicación permanecen en Domain, accesibles desde todas las capas. |
| Sistemas legados | WhatsApp es un servicio externo alcanzado por deep link HTTPS; no requiere un paquete de implementación propio. |
| Dependencias circulares | No existen: los imports previstos fluyen de Controller a Service y DTO, de Service a Domain, Repository e Infrastructure, y de Repository a Domain. |

## 4. Dependencias de import
| Origen | Destino | Motivo |
|---|---|---|
| Controller | DTO | Los controladores transportan datos de la API con DTO. |
| Controller | Service | Los controladores invocan los servicios de aplicación. |
| Service | Domain | Los servicios aplican reglas y manipulan entidades. |
| Service | Repository | Los servicios persisten y recuperan entidades mediante repositorios. |
| Service | Infrastructure | Los servicios usan el almacenamiento de medios. |
| Repository | Domain | Los repositorios persisten entidades del dominio. |

En Java estas dependencias se expresan con directivas `import`. Todas son unidireccionales, por lo que no hace falta extraer elementos a una capa inferior para romper ciclos. Las dependencias que involucran Controller, DTO y Service están previstas hasta que existan esas clases; Repository e Infrastructure ya se compilan en la construcción 1.

## 5. Elementos de implementación y objetos derivados
| Estereotipo | Elementos | Tratamiento |
|---|---|---|
| `«executable»` | `MelyFacialesApplication.java` | Se muestra: es el punto de arranque de la aplicación. |
| `«file»` | Archivos de `domain`, `repository` e `infrastructure`; `package-info.java` de `controller`, `service` y `dto`; `application.properties` | Se agrupan por paquete; no se dibuja un fichero por cada clase del modelo de diseño. |
| `«table»` | `servicios`, `publicaciones`, `resenas`, `administradoras` | Se muestran porque son artefactos desplegables definidos en `docs/08-diseno-de-la-base-de-datos.md`. |
| Derivados | Ficheros `.class`, JAR de Spring Boot y `frontend/dist/` de Vite | No se muestran: se regeneran desde el código fuente y no aportan información arquitectónica. |

Los ficheros se organizan en seis paquetes de implementación bajo `backend/src/main/java/com/melyfaciales/`: `controller`, `dto`, `service`, `repository`, `infrastructure` y `domain`; la clase ejecutable permanece en `com.melyfaciales`. El cliente React está en `frontend/src/` y los medios subidos en un volumen externo.

![Componentes de implementación](<images/modelo-de-implementacion/componentes-implementacion.png>)

## 6. Vista de implementación de la arquitectura
Esta vista complementa el modelo de despliegue documentado en `docs/05-descripcion-de-la-arquitectura.md` sin modificarlo: indica qué componentes físicos se ubican en el nodo de aplicación, en el nodo de datos y en el volumen de medios.

| Comprobación del modelo | Resultado |
|---|---|
| Cada clase del diseño tiene un fichero fuente correspondiente | Parcial: la construcción 1 cubre entidades, repositorios y almacenamiento; Controller, Service y DTO se incorporan en las construcciones 2 a 5. |
| Dependencias de import unidireccionales | Sí, según la sección 4; las previstas se activarán al crear esas clases. |
| Objetos derivados 1:1 excluidos del diagrama | Sí, `.class`, JAR y `frontend/dist/` no se dibujan. |
| Componentes agrupados en directorios por capa | Sí, seis paquetes de implementación más el cliente; la clase ejecutable queda en la raíz `com.melyfaciales`. |
| Ejecutable y tablas visibles | Sí, con estereotipos `«executable»` y `«table»`. |
| Estado de la construcción 1 | 22 pruebas JUnit 5 en verde: 4 de dominio, 10 de repositorios y 8 de almacenamiento; único artefacto `mely-faciales.jar`. |

## 7. Conclusión
La estructura de implementación mantiene la arquitectura en capas del diseño, organiza el backend en seis paquetes con la convención estándar de Java en inglés y deja preparado el orden de integración descrito en `docs/10-plan-de-integracion.md`. La construcción 1 está cerrada; las construcciones 2 a 6 permanecen pendientes.
