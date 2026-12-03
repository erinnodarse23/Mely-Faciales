# Plan de integración

> **Resumen ejecutivo.** Plan de construcciones para integrar incrementalmente los ocho casos de uso de Mely Faciales en Sprint 1, partiendo de los seis paquetes de implementación de `docs/09-modelo-de-implementacion.md`.

| Campo | Valor |
|---|---|
| Versión | 1.0 |
| Estado | Aprobado para Sprint 0; construcción 1 completada en Sprint 1 |
| Actualizado | 2026-12-03 |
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
| CU-01 | Consultar catálogo de servicios | `SubsistemaCatalogo` |
| CU-02 | Ver detalle de servicio | `SubsistemaCatalogo` |
| CU-03 | Publicar reseña | `SubsistemaResenas` + `SubsistemaMedios` |
| CU-04 | Consultar muro de reseñas | `SubsistemaResenas` |
| CU-05 | Contactar por WhatsApp | `SubsistemaIntegraciones` |
| CU-06 | Eliminar reseña | `SubsistemaIdentidad` + `SubsistemaResenas` |
| CU-07 | Iniciar sesión | `SubsistemaIdentidad` |
| CU-08 | Gestionar contenido del catálogo | `SubsistemaCatalogo` + `SubsistemaMedios` |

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
| 1 | Ninguno (base técnica) | Entidades, enumerados, repositorios, `DiscoMediaStorage`, esquema de PostgreSQL, paquetes `domain`, `repository` e `infrastructure` y 22 pruebas | 22 pruebas unitarias: 4 de dominio, 10 de repositorios y 8 de almacenamiento; solo `mely-faciales.jar` | Sin CP numerado; pruebas JUnit 5 de la construcción 1 |
| 2 | CU-05 | `ServicioService`, `ResenaService` y `WhatsAppLinkGenerator`; el paquete `service` deja de estar vacío | Prueba unitaria del deep link con el número `+5355795510` y mensaje por servicio | Sin CP numerado; prueba unitaria del generador con `+5355795510` y mensaje por servicio con JUnit 5 |
| 3 | CU-07 | `AuthService`, `Administradora` y regla de rol `ADMIN` | Inicio de sesión válido e inválido con respuesta esperada | Sin CP numerado; prueba unitaria de inicio de sesión válido e inválido con JUnit 5 |
| 4 | CU-01, CU-02, CU-04 | Controladores REST, DTO y API del catálogo y del muro | La API responde catálogo, detalle y muro de reseñas | CP-03-04 y CP-03-09 cubren el muro tras publicar; catálogo y detalle sin CP numerado, con JUnit 5 sobre la API REST y Vitest en el cliente |
| 5 | CU-03, CU-06, CU-08 | Foto opcional, borrado correctivo y edición de servicios | Flujo publicar → listar → eliminar y edición sin redespliegue | CP-03-01 a CP-03-10 con JUnit 5 sobre la API REST y CP-B-01 a CP-B-05 con JUnit 5 + Mockito; borrado y edición sin CP numerado, verificados en el flujo de esta construcción |
| 6 | Los ocho casos de uso | Cliente React, `npm run build` y despliegue del `frontend/dist/` | Smoke test del flujo crítico catálogo → reseña → WhatsApp contra la API desplegada | Humo E2E del flujo crítico; Vitest en el cliente; los 15 CP se ejecutan con JUnit 5 en las construcciones 4 y 5; evidencia en Git |

Cada construcción adiciona sus componentes a la anterior; ninguna incorpora un componente sin su prueba unitaria correspondiente. La construcción 1 está completada; las construcciones 2 a 6 permanecen pendientes.

## 5. Criterios de aceptación de la integración
- El resultado de cada construcción es ejecutable y se puede demostrar al final de la iteración.
- La secuencia de construcciones respeta las dependencias `import` del documento 09.
- El enlace de WhatsApp usa el número real y un mensaje contextual por servicio.
- No se incorpora agenda ni citas online: la cita se gestiona manualmente por WhatsApp.
- Los medios se almacenan fuera de la base de datos, en el volumen previsto en el modelo de despliegue.

## 6. Trazabilidad
El plan cubre RF-01 a RF-09 y los casos de uso CU-01 a CU-08, y se apoya en los seis paquetes de implementación, el modelo relacional y los patrones documentados en los documentos 07, 08 y 09.
