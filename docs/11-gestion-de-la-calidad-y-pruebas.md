# Gestión de la calidad y pruebas

> **Resumen ejecutivo.** El sistema usa una estrategia de pruebas por niveles y casos de prueba derivados de los casos de uso. `mvn -B test` ejecuta 236 pruebas JUnit 5 en verde y `npm test -- --run` 54 pruebas Vitest en verde; `npm run build` es correcto. Sprint 1 está cerrado y el despliegue queda para Sprint 2.

| Campo | Valor |
|---|---|
| Versión | 1.7 |
| Estado | Sprint 1 cerrado; 1-3, 4.1, 4.2, 5A, 5B y 6 verificadas; 15 CP ejecutados; despliegue pendiente |
| Actualizado | 2026-12-30 |
| Autor | Erin Nodarse |
| Gestión | Scrum |
| Modelado | UML |
| Sprint | 0 |

Navegación: [Modelo de implementación](09-modelo-de-implementacion.md) · [Plan de integración](10-plan-de-integracion.md) · [Organización y roles](12-organizacion-y-roles-del-proyecto.md)

## 1. Propósito, alcance y marcos
Este documento reúne la disciplina de calidad y la estrategia de pruebas del proyecto. La calidad se planifica, se gestiona y se controla desde la documentación; las pruebas se diseñaron en Sprint 0 y en Sprint 1 se ejecutaron todas las construcciones e incrementos: 236 pruebas JUnit 5 y 54 pruebas Vitest en verde. Los quince CP numerados quedaron ejecutados el 29 de diciembre de 2026 y las incidencias abiertas se registran en el acta de la sección 9.

| Marco | Papel en Mely Faciales | Límite de aplicación |
|---|---|---|
| Scrum | Metodología única: roles, artefactos, ceremonias y sprints | No se combina con otra metodología |
| PMBOK | Referencia de Planificar, Gestionar y Controlar la calidad | Sin declaración de certificación ni sustitución de Scrum |
| CMMI | Referencia de PPQA, verificación y validación | Solo como prácticas aplicables al proyecto |
| UML | Notación única de los modelos, de los tres flujos de actividad y del grafo de flujo | Un solo lenguaje de modelado |

El alcance cubre los requisitos funcionales RF-03 y RF-04, la gestión de RF-08 y los requisitos RF-10 a RF-12, los no funcionales RNF-01 a RNF-10, el caso de uso CU-03 y la construcción 5 del documento 10. Los estados son honestos: lo documentado está **Aplicado**, lo ejecutado en las construcciones 1 a 3, 4.1, 4.2, 5A y 5B se declara **Ejecutado** (236 pruebas JUnit 5 y 54 Vitest), lo que requiere código está **Preparado para Sprint 1** o **Referencia para Sprint 1** o **Referencia para Sprint 2**, y lo que no corresponde al producto se marca **No aplicable**. Los CP-03 y CP-B quedaron ejecutados y registrados el 29 de diciembre de 2026.

## 2. Calidad de software
La calidad de software es el grado en que un producto, componente o proceso cumple las necesidades y expectativas de las interesadas. Se mide sobre los requisitos explícitos y sobre las características implícitas esperadas en un producto profesional: menos defectos, mejor situación económica y clientas satisfechas.

| Atributo | RNF relacionado | Criterio observable en Mely Faciales | Estado |
|---|---|---|---|
| Eficiencia | RNF-01 | Carga inicial inferior a 2 s en móvil con conexión normal | Verificado en local (200 y 180 GET en paralelo, p95 < 500 ms); medición en producción pendiente |
| Usabilidad | RNF-02 | Diseño mobile-first usable a 320 px de ancho | Aplicado en la SPA; validación en producción pendiente |
| Usabilidad | RNF-03 | Contraste AA, textos alternativos y navegación por teclado | Aplicado en la SPA; validación en producción pendiente |
| Funcionalidad | RNF-04 | Títulos, meta descripción, Open Graph y palabras clave por servicio | Parcial: metadatos Open Graph globales (`og:type`, `og:title`, `og:description`, `og:image=/og-image.png`, dimensiones y alt) y `keywords` implementados en `index.html`; diferido a Sprint 2: OG/keywords por servicio, `canonical` y `sitemap.xml` con el origen HTTPS real (INC-05) |
| Seguridad | RNF-05 | HTTPS, validación de entradas, honeypot sin CAPTCHA y endpoints de administración protegidos | Aplicado en local; HTTPS y dominio pendientes en el despliegue de Sprint 2 |
| Mantenibilidad | RNF-06 | El contenido vive en base de datos; cambiar texto o video no exige redespliegue | Aplicado |
| Confiabilidad | RNF-07 | Sin cold starts visibles; decisión de despliegue pendiente en el ADR | Referencia para Sprint 2: requiere hosting/VM siempre activa |
| Mantenibilidad | RNF-08 | Arquitectura en capas y documentación oficial actualizada | Aplicado en la documentación y en `domain`, `repository` e `infrastructure` |
| Portabilidad | RNF-09 | Interfaz abstracta de almacenamiento de medios, sustituible sin tocar el resto | Aplicado en `DiscoMediaStorage` de la construcción 1 |
| Usabilidad | RNF-10 | Español neutro en interfaz y documentación | Aplicado en la documentación |

El costo de la calidad reúne las actividades realizadas para lograrla y los costos posteriores de su falta. Prevenir suele costar menos que corregir después de la inspección.

| Categoría | Actividad en el proyecto | Estado |
|---|---|---|
| Prevención | Planear la calidad, definir estándares, listas de chequeo y diseño de casos antes de codificar | Aplicado en la documentación |
| Evaluación | Revisiones técnicas, recopilación de medidas y ejecución de pruebas (236 en verde) | En curso (Sprint 1) |
| Falla interna | Defectos detectados antes del despliegue, corregidos dentro del sprint | Referencia para Sprint 1 |
| Falla externa | Defectos detectados después del despliegue, con impacto en la imagen del producto | Referencia para Sprint 1 |

## 3. Gestión y control de la calidad
![Flujo de gestión de la calidad](<images/gestion-de-la-calidad-y-pruebas/flujo-gestion-de-la-calidad.png>)

| Proceso | Qué hace en Mely Faciales | Evidencia |
|---|---|---|
| Planificar la calidad | Identifica requisitos y estándares y documenta cómo se demostrará el cumplimiento | Este documento y los RNF del documento 01 |
| Gestionar la calidad | Convierte el plan en actividades ejecutables: revisiones, listas de chequeo y diseño de pruebas | Documentos 10 y 11 y `SPRINTBOARD.md` |
| Controlar la calidad | Monitorea y registra resultados para evaluar el desempeño y la completitud de las salidas | Git, `CHANGELOG.md` y resultados Maven (236 pruebas) |

La prevención va antes que la inspección: la calidad se planifica, se diseña y se integra. La mejora continua sigue el ciclo planificar-hacer-revisar-actuar y se alimenta de cada cierre de entrega.

PPQA aporta una visión objetiva de los procesos y de los productos de trabajo. Evalúa la adherencia a las descripciones de proceso, los estándares y los procedimientos; comunica las **no conformidades** y las monitorea hasta garantizar su resolución. Con una sola desarrolladora, la objetividad se refuerza con listas de chequeo y con el registro de decisiones en Git.

| Práctica | Pregunta que responde | Frase de referencia |
|---|---|---|
| Verificación | ¿Los productos de trabajo reflejan los requisitos especificados? | «Lo construyó correctamente» |
| Validación | ¿El producto cumple su uso previsto en el entorno previsto? | «Construyó lo correcto» |

## 4. Estrategia de pruebas
![Flujo de estrategia y niveles de prueba](<images/gestion-de-la-calidad-y-pruebas/flujo-estrategia-y-niveles-de-prueba.png>)

La estrategia integra los métodos de diseño de casos en pasos planificados y describe cómo se planean, cuándo se ejecutan y qué esfuerzo consumen. El ciclo básico es **planificar → diseñar → implementar → ejecutar → evaluar**.

| Técnica | Cómo detecta defectos | Aplicación |
|---|---|---|
| Estática | Revisión de artefactos sin ejecutar el software | Revisiones de documentos, diseño y código con listas de chequeo |
| Dinámica | Ejecución del software con entradas válidas e inválidas | Casos CP-03 y CP-B en Sprint 1 |

Los principios de la prueba exigen definir resultados esperados, incluir entradas inválidas e inesperadas, no planear suponiendo que no hay defectos y aceptar que la prueba es una tarea creativa. El programador debe evitar probar su propio desarrollo; con una sola desarrolladora, ese principio se atiende con revisiones documentales y con la separación entre diseño y ejecución de pruebas.

Una buena prueba tiene alta probabilidad de encontrar un defecto, no es redundante, es la mejor de su clase para descubrir una familia de defectos y no resulta demasiado simple ni demasiado compleja. Una prueba exitosa es la que detecta defectos; las pruebas muestran la presencia de errores, nunca su ausencia.

## 5. Niveles y tipos
| Nivel | Objetivo | Momento | Estado |
|---|---|---|---|
| Unidad | Verificar una clase o un método de forma independiente | Sprint 1 | Ejecutadas: 236 pruebas JUnit 5 en verde con `mvn -B test` |
| Integración | Verificar la comunicación entre componentes y subsistemas | Sprint 1 | Ejecutada en 4.1 (login web/CSRF), 4.2 (API lectura), 5A (publicación, antiabuso y edición segura) y 5B (CRUD admin de servicios, eliminación física con huella antiabuso y errores JSON) |
| Regresión | Repetir un subconjunto de pruebas ante cada cambio | Sprint 1 | Ejecutada: `mvn -B test` (236 pruebas JUnit 5) y `npm test -- --run` (54 pruebas Vitest) ante cada cambio |
| Humo | Revisar rápido el flujo crítico de extremo a extremo | Sprint 1 | Referencia para Sprint 1 |
| Sistema | Ejercitar el sistema ensamblado por completo | Sprint 2 | Referencia para Sprint 2 |
| Validación | Comprobar acciones visibles y salidas reconocibles por la usuaria | Sprint 2 | Referencia para Sprint 2 |
| Aceptación | Confirmar los requisitos con Mely como dueña del negocio | Sprint 2 | Referencia para Sprint 2 |
| Alfa | Usuarios representativos en el sitio del desarrollador | No planificado | No aplicable: producto a medida con una sola dueña del negocio |
| Beta | Clientes seleccionados en entornos no controlados | No planificado | No aplicable: producto a medida con una sola dueña del negocio |

Los tipos funcionales ejercitan los requisitos funcionales ya diseñados, como RF-03 y RF-04. Los tipos no funcionales juzgan la operación del sistema: compatibilidad, seguridad, rendimiento, carga, estrés, estabilidad, volumen, usabilidad, recuperación, mantenibilidad, instalabilidad y portabilidad. La unidad de las construcciones 1 a 3 y la integración web/API de 4.1-4.2/5A/5B y los incrementos V7/V8/V9 ya tienen 236 pruebas ejecutadas; los quince CP numerados quedaron ejecutados y registrados en la sección 9.

## 6. Caja negra y diseño de casos desde el caso de uso
![Flujo de diseño de casos desde caso de uso](<images/gestion-de-la-calidad-y-pruebas/flujo-diseno-de-casos-desde-caso-de-uso.png>)

La caja negra ejerce la interfaz sin inspeccionar la lógica interna. Parte del caso de uso CU-03 Publicar reseña, que dice a la clienta qué esperar, al programador qué código escribir, al autor técnico qué documentar y al probador qué verificar.

La generación sigue tres pasos: identificar escenarios, derivar al menos un caso de prueba por escenario y asignar valores a los datos.

| Escenario de CU-03 | Condición que lo activa | Caso derivado |
|---|---|---|
| Publicación sin foto | Datos válidos y 0 fotos | CP-03-05 |
| Cuarta foto o foto inválida | Datos válidos con 4 fotos o archivo no imagen | CP-03-04 |
| Nombre ausente | Nombre vacío o solo espacios | CP-03-01 y CP-03-08 |
| Valoración inválida | Valoración 0 o 6 | CP-03-02 y CP-03-03 |
| Comentario ausente | Comentario vacío | CP-03-06 |
| Servicio no reconocido | Servicio inexistente | CP-03-07 |
| Texto especial | Acentos y caracteres especiales | CP-03-09 |
| Campo señuelo relleno | Robot rellena el campo oculto | CP-03-10 |

La matriz de casos recoge objetivo, precondición, entrada, pasos, resultado esperado y trazabilidad. Los valores se eligen dentro del rango, por debajo y por encima del intervalo, y según las reglas de negocio: la valoración va de 1 a 5, el nombre y el comentario no pueden estar vacíos y el servicio debe existir. Estos últimos son los valores límite y de regla de negocio que alimentan la matriz de la sección 8.

## 7. Caja blanca
Se analiza `ResenaService.publicar`, que valida los datos, admite de 0 a 3 fotos opcionales, rechaza duplicados por huella/IP, guarda las fotos mediante `MediaStorage` y persiste la reseña con estado `PUBLICADA`. El pseudocódigo conservado es:

```text
1  publicar(resena):
2    si nombreClienta.esVacio(): lanzar ValidacionException
3    si valoracionFueraDeRango(resena.valoracion): lanzar ValidacionException
4    si comentario.esVacio(): lanzar ValidacionException
5    si fotos.tamano() > 3 o algunaFotoInvalida(fotos): lanzar ValidacionException
6    si existePorHuellaOHuellaIp(): lanzar ValidacionException("Solo se permite una reseña por persona.")
7    fotoUrls = mediaStorage.guardarFotos(fotos)
8    resena.fotoUrls = fotoUrls
9    resena.estado = PUBLICADA
10   resena.editableHasta = ahora() + 5 minutos; resena.tokenEdicionHash = hashSeguro()
11   resenaRepository.save(resena)
12   retornar DTO con token de edición
```

![Grafo de flujo de publicar](<images/gestion-de-la-calidad-y-pruebas/grafo-flujo-publicar.png>)

| Nodo | Significado |
|---|---|
| 1 | Entrada a `publicar`. |
| 2 | Predicado: nombre de la clienta vacío. |
| 3 | Lanzar excepción por nombre inválido. |
| 4 | Predicado: valoración fuera de 1 a 5. |
| 5 | Lanzar excepción por valoración inválida. |
| 6 | Predicado: comentario vacío. |
| 7 | Lanzar excepción por comentario inválido. |
| 8 | Predicado: más de 3 fotos o foto inválida. |
| 9 | Lanzar excepción por exceso de fotos o foto inválida. |
| 10 | Verificar huella/IP y guardar de 0 a 3 fotos. |
| 11 | Asignar estado `PUBLICADA`, plazo de 5 minutos y token; guardar la reseña. |
| 12 | Retornar el DTO con token de edición y respuesta `201 Created`. |

El grafo tiene 12 nodos y 15 aristas, con cuatro nodos predicado en las líneas 2, 4, 6 y 8. La complejidad ciclomática coincide por tres vías: `V(G)=P+1=A-N+2=5`, con cinco regiones incluida la exterior. Por tanto hacen falta cinco caminos independientes.

| Camino | Secuencia de nodos | Condición que introduce | Resultado esperado |
|---|---|---|---|
| C1 | 1-2-3-12 | Nombre vacío, verdadero | Excepción de validación |
| C2 | 1-2-4-5-12 | Valoración fuera de rango, verdadero | Excepción de validación |
| C3 | 1-2-4-6-7-12 | Comentario vacío, verdadero | Excepción de validación |
| C4 | 1-2-4-6-8-10-11-12 | Hasta 3 fotos válidas y sin duplicado | Guarda fotos y reseña; responde `201` |
| C5 | 1-2-4-6-8-9-12 | Cuarta foto, foto inválida o duplicado, verdadero | Excepción de validación antes de tocar almacenamiento |

| Id | Camino | Datos de entrada | Resultado esperado |
|---|---|---|---|
| CP-B-01 | C1 | Nombre vacío, valoración 4, comentario válido | `ValidacionException` antes de tocar almacenamiento |
| CP-B-02 | C2 | Nombre válido, valoración 0, comentario válido | `ValidacionException` antes de tocar almacenamiento |
| CP-B-03 | C3 | Nombre válido, valoración 4, comentario vacío | `ValidacionException` antes de tocar almacenamiento |
| CP-B-04 | C4 | Datos válidos, 0..3 fotos JPG y sin duplicado | Se invoca `guardarFotos` y luego `save` |
| CP-B-05 | C5 | Datos válidos con 4 fotos, foto inválida o reseña duplicada | `ValidacionException` antes de tocar almacenamiento |

## 8. Casos de prueba y ejecución
Los diez casos de caja negra y los cinco caminos de caja blanca conservan su trazabilidad. Los 15 CP se ejecutaron en la QA en vivo del 29 de diciembre de 2026 y quedaron registrados con resultado real; ninguno quedó sin ejecutar.

| Id | Entrada | Pasos | Resultado esperado | Trazabilidad |
|---|---|---|---|---|
| CP-03-01 | Nombre vacío; resto válido | Enviar `POST /api/resenas` | `400 Bad Request`; no se guarda la reseña | RF-03, CU-03 |
| CP-03-02 | Valoración 0; resto válido | Enviar `POST /api/resenas` | `400 Bad Request`; mensaje de rango inválido | RF-03, CU-03 |
| CP-03-03 | Valoración 6; resto válido | Enviar `POST /api/resenas` | `400 Bad Request`; mensaje de rango inválido | RF-03, CU-03 |
| CP-03-04 | Valoración 1; 4 fotos o archivo inválido | Enviar `POST /api/resenas` | `400 Bad Request`; no se guarda la reseña | RF-03, CU-03 |
| CP-03-05 | Valoración 5; sin fotos o hasta 3 JPG válidas | Enviar `POST /api/resenas` | `201 Created`; reseña `PUBLICADA` con 0..3 `fotoUrls` | RF-03, RNF-09, CU-03 |
| CP-03-06 | Comentario vacío; resto válido | Enviar `POST /api/resenas` | `400 Bad Request` con `campos.comentario="El comentario es obligatorio"`; no se guarda la reseña (mensaje determinista tras corregir la anotación `@Size`) | RF-03, CU-03 |
| CP-03-07 | Servicio inexistente; resto válido | Enviar `POST /api/resenas` | `404 Not Found` con `"Servicio no disponible"` (coherente con el documento 04 y `ResenaEscrituraTest`) | RF-03, CU-03 |
| CP-03-08 | Nombre con solo espacios en blanco | Enviar `POST /api/resenas` | `400 Bad Request`; validación de entradas | RNF-05, CU-03 |
| CP-03-09 | Comentario con acentos y caracteres especiales | Enviar `POST /api/resenas` y consultar el muro | `201 Created`; el texto se muestra sin alterar | RNF-10, RF-04, CU-03 |
| CP-03-10 | Campo señuelo rellenado; resto válido | Enviar `POST /api/resenas` | `400 Bad Request`; no se guarda la reseña | RNF-05, CU-03 |

La gestión de servicios con `incluye` **o** `opciones[]`, precio opcional y orden interno (RF-08 y RF-10 a RF-12) se verifica en 5B con pruebas de API (201/400/401/403/200/204/404, eliminación física con bloqueo de huellas y opciones conservadas). La media sigue el contrato vigente: servicio común = video **o** hasta 10 fotos a nivel de servicio, con parte multipart `reemplazar=true` al editar con «Reemplazar fotos actuales al guardar» (borra fotos, `imagen_url`, `video_url` y archivos anteriores incluso sin fotos nuevas); servicio con opciones = media optativo solo por opción (**un video o hasta 3 fotos**, excluyentes), sin media general (`V9__opciones_media.sql`, multipart `opcion-<i>-fotos` / `opcion-<i>-video` / `opcion-<i>-reemplazar`). El límite de 0..3 fotos de reseña y el antiabuso se cubren con CP-03-04, CP-03-05 y CP-B-05.

| Capa | Herramienta | Qué cubre | Estado |
|---|---|---|---|
| Backend · unidad (construcción 1) | JUnit 5 | Dominio, repositorios JPA y almacenamiento de medios en disco | Ejecutada: 35 pruebas en verde (4 de dominio, 12 de repositorios y 19 de almacenamiento) |
| Backend · unidad (construcción 2) | JUnit 5 | Generador de enlaces de WhatsApp | Ejecutada: 8 pruebas en verde (enlace válido, normalización, número nulo o sin dígitos, número implausible, prefijo 00, acentos, número ausente y servicio inválido) |
| Backend · unidad (construcción 3) | JUnit 5 + Mockito | Autenticación de administradoras | Ejecutada: 10 pruebas en verde (válidas, usuario con espacios, usuario recortado verificado, clave incorrecta, usuario inexistente, clave no configurada, usuario en blanco/nulo, clave en blanco/nula, clave Unicode y rol nulo) |
| Backend · unidad | JUnit 5 + Mockito | `ResenaService.publicar` con `MediaStorage` y `ResenaRepository` aislados; caminos CP-B | Ejecutada en el total vigente de 236 pruebas JUnit 5 |
| Backend · web/integración (construcción 4.1) | JUnit 5 + Spring Boot Test + MockMvc | Login web CU-07 (`/acceso`, `/panel`, CSRF, límite de intentos) | Ejecutada: 19 pruebas en verde (4 IntentosAcceso, 3 AutenticacionMely, 12 AccesoWeb; incluye logout/sesión/CSRF/guardas API) |
| Backend · API lectura (construcción 4.2) | JUnit 5 + Spring Boot Test + MockMvc + Mockito | Catálogo/detalle/muro (/api/servicios, /api/servicios/{id}, /api/resenas), dominio/repositorio de lectura | Ejecutada: 19 pruebas en verde (2 dominio, 5 repositorio, 7 servicio, 5 controlador) + ajustes P0/P1 cubiertos por total acumulado |
| Backend · API admin catálogo (construcción 5B) | JUnit 5 + Spring Boot Test + MockMvc | CRUD admin de servicios y opciones (ADMIN+CSRF, multipart), eliminación física y huella, detalle público/admin, GET por id de servicio, 400/401/403/404 con `mensaje`; sin endpoints de microservicios ni de «Sobre mí» | Ejecutada: 21 pruebas en verde (CatalogoAdminTest) |
| Backend · integración | JUnit 5 sobre la API REST | `POST /api/resenas` con antiabuso y 0..3 fotos | Ejecutada en ResenaEscrituraTest y en los CP-03 de la QA en vivo del 29 de diciembre de 2026 |
| Backend · concurrencia (INC-07) | JUnit 5 + Spring Boot Test + MockMvc + `CountDownLatch` | Doble baja y doble edición simultánea de servicio/reseña sobre H2 con `mely.media.dir=target/test-media` | Ejecutada: 3 pruebas en verde (ConcurrenciaInc07Test), sin `500` ni archivos huérfanos |
| Backend · media por opción (V9) y reemplazo en servicio común | JUnit 5 + Spring Boot Test + MockMvc | 3 fotos por opción, rechazo de 4 fotos y de video+fotos en la misma opción, video de 20 MB aceptado y >20 MB rechazado, servicio con opciones sin media general, servicio común intacto y limpieza `afterCommit`; además `servicioComunConReemplazarSinFotosNuevasBorraFotosYArchivos`, `servicioComunSinReemplazarYSinFotosNuevasConservaFotos` y `servicioComunConReemplazarYFotoNuevaDejaSoloLaNueva` en `OpcionesMediaTest` (PUT con `reemplazar=true`, sin fotos nuevas o con una nueva, sin huérfanos en `target/test-media`) | Ejecutada: 10 pruebas en verde (OpcionesMediaTest), además de casos adaptados en `CatalogoAdminTest`, `ServicioControllerTest` y `ServicioServiceTest` |
| Backend · humo E2E | Prueba de humo de extremo a extremo | Flujo crítico catálogo → reseña → WhatsApp configurable mediante `MELY_WHATSAPP_NUMERO` | Referencia para Sprint 1 |
| Frontend · React | Vitest | Catálogo `/servicios` con media por opción (hasta 3 fotos o 1 video) y servicio común intacto (video o hasta 10 fotos), «Incluye», opciones, detalle, muro de reseñas, formulario admin y contrato multipart, incluidos `envía reemplazar solo en servicios comunes cuando reemplazarFotos es true` (`client.test.ts`) y `marcar Reemplazar fotos actuales sin fotos nuevas borra las fotos del servicio común` (`App.test.tsx`) | Ejecutada: 54 pruebas en verde (3 archivos: App.test.tsx, client.test.ts, Resultados.test.tsx); 36 correspondían al cierre de la construcción 6 |

Las construcciones 1 a 3, 4.1, 4.2, 5A, 5B, 6 y los incrementos «Resultados» (V7), «Eliminación definitiva y huella antiabuso» (V8) y «Media por opción» (V9) están implementados y verificados con el total vigente de 236 pruebas JUnit 5 (`mvn -B test`) y 54 pruebas Vitest (`npm test -- --run`), con `npm run build` correcto. Las cifras 196/36 corresponden al cierre de la construcción 6. Los 15 CP quedaron ejecutados y registrados el 29 de diciembre de 2026 (acta de la sección 9). La regresión JVM se ejecuta con `mvn test` ante cada cambio, sin integración continua activa.

## 9. Criterios de cierre y trazabilidad
Los quince casos están **Ejecutados** y su resultado real quedó registrado en la QA en vivo del 29 de diciembre de 2026. Las pruebas JUnit 5 y Vitest vigentes complementan —y no sustituyen— a esos CP.

### Acta de la QA en vivo (2026-12-29)

Ejecución sobre el entorno local sin detener ni reiniciar los servicios: los diez CP-03 y los cinco CP-B pasaron con evidencia de validación de entradas, selección de servicios y opciones, 0..3 fotos, antiabuso por huella e IP, edición por token, muro público, CSRF y roles, concurrencia paralela (20 personas, 8 por huella, 8 por IP y 60 lecturas), carga (200 GET y 180 GET en paralelo con p95 por debajo de 500 ms) y limpieza exacta frente al snapshot inicial, sin datos de prueba residuales.

Incidencias y decisiones registradas:

- **INC-03 (cosmética, abierta):** `POST /salir` sin token CSRF devuelve el JSON genérico 403 de Spring en lugar de `{"mensaje":"Acceso denegado"}`. Sin impacto funcional; diferida a Sprint 2.
- **INC-05 (diferida a Sprint 2):** ya existen metadatos Open Graph globales (`og:type`, `og:title`, `og:description`, `og:image=/og-image.png`, `og:image:width=1200`, `og:image:height=630`, `og:image:alt`) y `keywords` en `index.html`; quedan pendientes los metadatos OG/keywords por servicio, `canonical` y `sitemap.xml` con el origen HTTPS real.
- **CORS de entorno:** el perfil local amplió `mely.cors.origenes` a `http://localhost:5173,http://[::1]:5175` para que los envíos del frontend funcionen en el puerto donde escucha Vite. En despliegue se inyectará el origen real por configuración, sin modificar `SecurityConfig`.
- **Riesgo de diseño en BD:** no existe `UNIQUE` sobre la huella normalizada ni sobre la ventana de IP en `resenas`; la exclusión depende de la lógica de `ResenaService`. Se propone evaluar una restricción o bloqueo a nivel de base de datos en Sprint 2.
- **INC-07 (concurrencia, detectada en la QA complementaria y resuelta):** dos peticiones simultáneas de baja o edición sobre el mismo recurso devolvieron `1×204/200 + 1×500` en vez de `404`/`200`, con archivos de medios huérfanos en las bajas. Corregido con `@Lock(LockModeType.PESSIMISTIC_WRITE)` sobre la fila en `editar`, `eliminar`, `actualizarServicio` y `eliminarServicio`, traducción de conflictos residuales a `404`/`409` en los servicios y en `ApiExceptionHandler`, y limpieza `afterCommit` idempotent y best-effort sin cambios en la lectura de medios. Verificado con `ConcurrenciaInc07Test` (3 pruebas con `CountDownLatch` sobre H2 y `mely.media.dir=target/test-media`): doble `DELETE /api/servicios/{id}` y doble `DELETE /api/resenas/{id}` → `1×204 + 1×404`, una sola fila en `resena_huellas_bloqueadas` y sin huérfanos en disco; doble `PUT /api/resenas/{id}` con el mismo token → `1×200 + 1×404/409` sin `500`, con `resena_fotos` y disco coincidentes. El parche está verificado por pruebas automatizadas y se activará al desplegar el artefacto actualizado.
- **Límite de carga de medios alineado (2026-12-30):** `spring.servlet.multipart.max-file-size=20MB` y `max-request-size=100MB` en `application.properties` y `application-test.properties` están alineados con `MAX_VIDEO=20 MB` de `DiscoMediaStorage` (ya no hay tope efectivo de 6 MB); un video de más de 20 MB responde `413` y se cubre en `ServicioServiceTest` junto con el caso límite de 20 MB aceptado.
- **NOTA-01 (dato real de la usuaria):** `/media/fotos/85c1c904-654c-4841-afdf-76eb2950ca4d_avatar.jpg` está ausente en disco; no se regenera ni se modifica porque pertenece al contenido real.
- **NOTA-02 (contrato de resultados):** `ResultadoSesionRequest.nuevaFoto` es obligatorio en la API de resultados; la conservación o sustitución de la foto sigue la regla determinista por `id` y `nuevaFoto`.

| Evidencia de origen | Cubierta por | Estado |
|---|---|---|
| RF-03 Publicar reseña | CP-03-01 a CP-03-10 y CP-B-01 a CP-B-05 | Ejecutado |
| RF-04 Mostrar reseñas | CP-03-05 y CP-03-09 | Ejecutado |
| RNF-05 Seguridad | CP-03-08 y CP-03-10 | Ejecutado |
| RNF-09 Almacenamiento de medios | CP-03-05 y CP-B-04 | Ejecutado |
| RNF-10 Idioma | CP-03-09 | Ejecutado |
| RF-08 y RF-10 a RF-12 Gestión de servicios con opciones, media por opción, video o fotos en servicio común y precio opcional | Implementada en 5B/6 y ampliada con V9 (`OpcionesMediaTest` y nuevos casos Vitest); sin CP numerado adicional | Implementado, sin CP numerado |
| CU-03 Publicar reseña | Los quince casos | Ejecutado |
| Construcción 5 del documento 10 | CP-03-01 a CP-03-10 y CP-B-01 a CP-B-05 | Ejecutado |

La trazabilidad se apoya en el documento 01 para los requisitos, en el documento 04 para la realización de CU-03, en el documento 10 para la construcción 5, en `SPRINTBOARD.md` para el progreso y en `CHANGELOG.md` para cada cierre. Las revisiones de calidad y las no conformidades se registran con el mismo criterio que el resto de la documentación, sin introducir fuentes externas.

---

*Mely Faciales · Documentación oficial · Sprint 1 cerrado · Actualizado: 2026-12-30*
