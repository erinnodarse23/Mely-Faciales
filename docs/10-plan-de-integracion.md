# Plan de integración

> **Resumen ejecutivo.** Plan de construcciones para integrar incrementalmente los ocho casos de uso de Mely Faciales en Sprint 1, partiendo de los seis paquetes de implementación de `docs/09-modelo-de-implementacion.md`. El alcance nuevo de tratamientos, precios, contenido «Sobre mí» y foto obligatoria se incorpora como previsto en las construcciones 4 y 5.

| Campo | Valor |
|---|---|
| Versión | 1.4 |
| Estado | Aprobado para Sprint 0; construcciones 1 a 3 completadas; alcance nuevo previsto para las construcciones 4 y 5 |
| Actualizado | 2026-12-05 |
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
| CU-01 | Consultar catálogo de servicios y tratamientos | `SubsistemaCatalogo` |
| CU-02 | Ver detalle de servicio con tratamientos | `SubsistemaCatalogo` |
| CU-03 | Publicar reseña con foto obligatoria | `SubsistemaResenas` + `SubsistemaMedios` |
| CU-04 | Consultar muro de reseñas | `SubsistemaResenas` |
| CU-05 | Contactar por WhatsApp | `SubsistemaIntegraciones` |
| CU-06 | Eliminar reseña | `SubsistemaIdentidad` + `SubsistemaResenas` |
| CU-07 | Iniciar sesión | `SubsistemaIdentidad` |
| CU-08 | Gestionar servicios, tratamientos, precios y «Sobre mí» | `SubsistemaCatalogo` + `SubsistemaMedios` |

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
| 4.1 | CU-07 (web) | `AuthController` (web), `SecurityConfig`, `AutenticacionMely`, `IntentosAcceso`, Thymeleaf (`acceso.html`, `panel.html`), `data.sql` | Login web en `/acceso`, redirección a `/panel`, rechazo de credenciales/bloqueo y protección por rol/CSRF | 13 pruebas JUnit 5/MockMvc (3 IntentosAcceso, 3 AutenticacionMely, 7 AccesoWeb); sin CP numerado |
| 4 | CU-01, CU-02, CU-04 | Controladores REST, DTO, `ServicioService`, `ResenaService`, API del catálogo y del muro, `MicroServicio`, relación N:M `servicio_microservicio`, carrusel, servicio desplegable y bloque «Sobre mí» (previsto) | La API responde catálogo, detalle con tratamientos, muro de reseñas y contenido «Sobre mí» | Muro verificado con reseñas sembradas; catálogo, tratamientos y «Sobre mí» sin CP numerado, con JUnit 5 sobre la API REST y Vitest en el cliente; la publicación con foto se valida en la construcción 5 con CP-03-05 y CP-03-09 |
| 5 | CU-03, CU-06, CU-08 | `ResenaService.publicar`, foto obligatoria, gestión de servicios, tratamientos, precios y «Sobre mí», borrado lógico y edición (previsto) | Flujo publicar → listar → eliminar, alta y edición de servicios y tratamientos, y edición de «Sobre mí» sin redespliegue | CP-03-01 a CP-03-10 con JUnit 5 sobre la API REST y CP-B-01 a CP-B-05 con JUnit 5 + Mockito; gestión y borrado lógico sin CP numerado, verificados en el flujo de esta construcción |
| 6 | Los ocho casos de uso | Cliente React, `npm run build` y despliegue del `frontend/dist/` | Smoke test del flujo crítico catálogo → reseña → WhatsApp contra la API desplegada | Humo E2E del flujo crítico; Vitest en el cliente; los 15 CP se ejecutan con JUnit 5 en la construcción 5; evidencia en Git |

Cada construcción adiciona sus componentes a la anterior; ninguna incorpora un componente sin su prueba unitaria correspondiente. Las construcciones 1 a 3 están completadas; las construcciones 4 a 6 permanecen pendientes. Las entidades `MicroServicio` y `SobreMi`, la relación N:M, `Servicio.precio` y la foto obligatoria de `Resena` están previstas para las construcciones 4 y 5; no se implementan en esta tanda.

## 5. Criterios de aceptación de la integración
- El resultado de cada construcción es ejecutable y se puede demostrar al final de la iteración.
- La secuencia de construcciones respeta las dependencias `import` del documento 09.
- El enlace de WhatsApp usa el número real y un mensaje contextual por servicio.
- La foto de la reseña es obligatoria y una foto ausente o inválida devuelve error.
- La gestión de servicios, tratamientos, precios y «Sobre mí» se realiza sin volver a desplegar; la baja de servicios es lógica (`activo = false`) para conservar sus reseñas.
- No se incorpora agenda ni citas online: la cita se gestiona manualmente por WhatsApp.
- Los medios se almacenan fuera de la base de datos, en el volumen previsto en el modelo de despliegue.

## 6. Trazabilidad
El plan cubre RF-01 a RF-12 y los casos de uso CU-01 a CU-08, y se apoya en los seis paquetes de implementación, el modelo relacional y los patrones documentados en los documentos 07, 08 y 09. RF-10, RF-11 y RF-12, junto con la ampliación de RF-03 y RF-08, quedan previstos para las construcciones 4 y 5.
