# Modelo de Análisis del Sistema

> **Resumen ejecutivo.** 8 casos de uso, 19 clases del análisis y 18 diagramas (1 global, 1 de paquetes, 8 de clases y 8 de colaboración). Los diagramas se referencian desde `images/diagramas de clases del analisis/`, salvo el modelo global, que se incrusta en la sección 3. Sprint 1 cerrado con las construcciones 1, 2, 3, 4.1, 4.2, 5A, 5B y 6 Done e incrementos «Resultados» (V7), «Eliminación definitiva y huella antiabuso» (V8) y «Media por opción» (V9); backend 233 pruebas JUnit 5 y frontend 52 pruebas Vitest en verde. Los PNG conservan su diseño histórico: carrusel de tratamientos, `?tratamiento=`, `MicroServicio`/`servicio_microservicio` y edición de «Sobre mí» se conservan como historia/esquema, pero no se exponen en la API/UI vigente.

| Campo | Valor |
|---|---|
| Versión | 1.2 |
| Estado | Aprobado para Sprint 0; Sprint 1 cerrado (1, 2, 3, 4.1, 4.2, 5A, 5B y 6 Done); despliegue pendiente para Sprint 2 |
| Verificación | Backend 233 pruebas JUnit 5 en verde (`mvn -B test`); frontend 52 pruebas Vitest en verde (`npm test -- --run`) y `npm run build` OK |
| Actualizado | 2026-12-21 |
| Autor | Erin Nodarse |
| Gestión | Scrum |
| Modelado | UML |
| Sprint | 0 |

**Índice de secciones:** 1. Contexto · 2. Modelo de Casos de Uso · 3. Paquetes y clases · 4. Realizaciones · 5. Trazabilidad · 6. Cobertura · 7. Conclusiones.

## 1. Contexto
Este documento recoge el análisis del sistema de Mely Faciales mediante modelado UML: Modelo de Casos de Uso del Sistema, clases del análisis (interfaz, control y entidad) y realizaciones de caso de uso con sus diagramas de clases y de colaboración. Estos artefactos se producen dentro del flujo de análisis planificado en SPRINTBOARD.md, bajo el marco de trabajo Scrum.

**Importante:** este archivo no contiene los diagramas. Todos los diagramas están exportados como imágenes en:
`images/diagramas de clases del analisis/clases/` (diagramas de clases del análisis)
`images/diagramas de clases del analisis/colaboracion/` (diagramas de colaboración)

## 2. Modelo de Casos de Uso del Sistema
Actores: Cliente (primario), Administradora = Mely (secundario), WhatsApp (sistema externo).

| ID | Caso de Uso | Actor | Prioridad |
|---|---|---|---|
| CU-01 | Consultar catálogo de servicios (con «Sobre mí» fijo) | Cliente | Alta (Done en 4.2/6) |
| CU-02 | Ver detalle de servicio (video o fotos, descripción, `incluye` u `opciones[]`) | Cliente | Alta (Done en 4.2/6) |
| CU-03 | Publicar y editar reseña (0..3 fotos, valoración, servicios/opciones, comentario y token de edición) | Cliente | Alta (Done en 5A/6) |
| CU-04 | Consultar muro de reseñas | Cliente | Alta |
| CU-05 | Contactar por WhatsApp según servicio | Cliente | Alta |
| CU-06 | Eliminar reseña (el admin no publica, aprueba ni edita) | Administradora | Alta (Done en 5A/6) |
| CU-07 | Iniciar sesión en `/acceso` de forma discreta | Administradora | Alta (Done en 4.1) |
| CU-08 | Gestionar servicios, opciones y precios sin volver a desplegar | Administradora | Media (Done en 5B/6) |

## 3. Paquetes y clases del análisis
Paquetes: `Paquete_Interfaz` (Boundary), `Paquete_Negocio` (Control), `Paquete_Dominio` (Entity).

![Paquetes del análisis](<images/diagramas de clases del analisis/paquetes/paquetes-analisis.png>)

| Estereotipo | Significado |
|---|---|
| Interfaz (Boundary) | Frontera con el usuario o con un sistema externo |
| Control | Coordina un caso de uso y a las entidades |
| Entidad | Información del dominio del negocio |

| Estereotipo | Clase | Paquete | Responsabilidad |
|---|---|---|---|
| Interfaz | CI_Portada | Interfaz | Portada y navegación |
| Interfaz | CI_CatalogoServicios | Interfaz | Lista de servicios activos |
| Interfaz | CI_DetalleServicio | Interfaz | Micro-video, descripción y CTA |
| Interfaz | CI_MuroReseñas | Interfaz | Muro de reseñas |
| Interfaz | CI_FormularioReseña | Interfaz | Captura datos, foto y valoración |
| Interfaz | CI_PanelAdmin | Interfaz | Listado y borrado de reseñas |
| Interfaz | CI_Login | Interfaz | Credenciales de administradora |
| Interfaz | CI_WhatsApp | Interfaz | Frontera con WhatsApp (sistema externo) |
| Control | CC_GestorServicios | Negocio | Consulta y gestión del catálogo, opciones y precios (`incluye` o `opciones[]`; video o fotos) |
| Control | CC_GestorReseñas | Negocio | Validar, publicar, editar con token, listar y eliminar (solo admin) |
| Control | CC_GestorMedios | Negocio | Guardar fotos/videos vía MediaStorage |
| Control | CC_GestorAutenticación | Negocio | Sesión y rol ADMIN con login discreto y CSRF |
| Control | CC_GestorWhatsApp | Negocio | Construir wa.me con número configurable mediante `MELY_WHATSAPP_NUMERO` y mensaje contextual |
| Entidad | CE_Servicio | Dominio | id, nombre, descripción, `incluye`, videoUrl, imagenUrl derivada de la primera foto, precio opcional, `orden` interno, activo, opciones[] |
| Entidad | CE_MicroServicio | Dominio | Histórico: conservado en esquema pero no expuesto en la API/UI |
| Entidad | CE_SobreMi | Dominio | Bloque fijo del frontend; la tabla se conserva en esquema pero no se expone ni se edita desde la API/UI |
| Entidad | CE_Reseña | Dominio | id, nombreClienta, apellido, servicios/opciones, valoración, comentario, 0..3 fotos, estado, fecha, huella/IP, token y plazo de edición (5 min) |
| Entidad | CE_Publicacion | Dominio | Galería: tipo FOTO/VIDEO, url, descripción |
| Entidad | CE_Administradora | Dominio | usuario, nombre, rol |

El catálogo vigente usa `CE_Servicio` con `incluye` **o** `CE_ServicioOpcion` (`opciones[]`), y video **o** hasta 10 fotos; `imagenUrl` se deriva de la primera foto y `orden` es interno. `CE_Reseña` se relaciona con varias servicios y opciones mediante `resena_servicios`/`resena_opciones` y admite 0..3 fotos. La relación N:M con `CE_MicroServicio`/`servicio_microservicio` y el bloque editable `CE_SobreMi` son históricos: conservados en esquema pero no expuestos en la API/UI; el bloque «Sobre mí» es fijo en la SPA.

**Diagrama global:** ![Modelo global de clases del análisis](<images/diagramas de clases del analisis/clases/modelo-analisis-clases.png>)

## 4. Realizaciones de los casos de uso
Para cada caso de uso se entrega un diagrama de clases del análisis y un diagrama de colaboración con mensajes numerados sobre enlaces; los escenarios alternos van en trazo discontinuo.

### CU-01 — Consultar catálogo de servicios
Actor: Cliente. Precondición: web accesible. Postcondición: catálogo de servicios activos visible, con «Sobre mí» como bloque fijo; no hay carrusel global de tratamientos.
Flujo principal: entra → ve «Sobre mí» y el catálogo activo ordenado internamente. Alterno: sin servicios activos muestra "Próximamente".
- Diagrama de clases: ![Diagrama de clases CU-01](<images/diagramas de clases del analisis/clases/CU-01-clases.png>)
- Diagrama de colaboración: ![Colaboración CU-01](<images/diagramas de clases del analisis/colaboracion/CU-01-colaboracion.png>)
- Mensajes principales (el PNG conserva el carrusel histórico): 1: Entra · 2: mostrarCatalogo() · 3: contenido «Sobre mí» fijo · 4: listarServicios() · 5: buscarActivos() · 6: servicios con `incluye` u `opciones[]` y video o fotos · 7: orden interno · 8: contenido y lista · 9: Mostrar «Sobre mí» y catálogo / 9a: Sin servicios activos: Próximamente.

### CU-02 — Ver detalle de servicio
Actor: Cliente. Postcondición: detalle con precio opcional, descripción, `incluye` u `opciones[]`, video o fotos y CTA de WhatsApp. No se usa deep link `?tratamiento=`.
Alternos: sin video → imagen derivada de la primera foto; opción ajena al servicio → 400 «La opción no pertenece al servicio».
- Diagrama de clases: ![Diagrama de clases CU-02](<images/diagramas de clases del analisis/clases/CU-02-clases.png>)
- Diagrama de colaboración: ![Colaboración CU-02](<images/diagramas de clases del analisis/colaboracion/CU-02-colaboracion.png>)
- Mensajes principales (el PNG conserva los tratamientos históricos): 1: Selecciona tarjeta · 2: mostrarDetalle() · 3: obtenerDetalle() · 4: buscar() · 5: opciones activas ordenadas por ID estable · 6: fotos del servicio · 7: datos · 8: precio opcional y videoUrl o fotoUrl · 9: Mostrar detalle y CTA / 9a: Sin video: imagen derivada de la primera foto / 9b: Sin opciones: solo `incluye`.

### CU-03 — Publicar y editar reseña
Actor: Cliente. Postcondición: reseña visible con estado PUBLICADA y foto opcional (0..3); el token recibido permite editar TODOS los campos solo durante 5 minutos. Alternos: datos inválidos, foto inválida, huella/IP repetida con el mensaje «Solo se permite una reseña por persona.», token inválido o plazo vencido.
- Diagrama de clases: ![Diagrama de clases CU-03](<images/diagramas de clases del analisis/clases/CU-03-clases.png>)
- Diagrama de colaboración: ![Colaboración CU-03](<images/diagramas de clases del analisis/colaboracion/CU-03-colaboracion.png>)
- Mensajes principales (el PNG conserva la foto obligatoria histórica): 1: Dejar reseña · 2: listarServicios() · 3: servicios y opciones · 4: selecciones · 5: Mostrar formulario · 6: Ingresar datos y 0..3 fotos · 7: validar() · 8a: Error: datos inválidos · 9a: Mostrar error · 8b: guardarFotos() · 9b: fotoUrls · 8c: Error: foto inválida o más de 3 · 9c: Mostrar error · 10: crear() · 11: crearReseña(PUBLICADA, huella, IP, token, 5 min) · 12: reseña creada · 13: publicar · 14: Confirmación y token de edición.

### CU-04 — Consultar muro de reseñas
Actor: Cliente. Postcondición: muro visible. Alterno: muro vacío → "Sé la primera en opinar".
- Diagrama de clases: ![Diagrama de clases CU-04](<images/diagramas de clases del analisis/clases/CU-04-clases.png>)
- Diagrama de colaboración: ![Colaboración CU-04](<images/diagramas de clases del analisis/colaboracion/CU-04-colaboracion.png>)
- Mensajes principales: 1: Ver reseñas · 2: listarPublicadas() · 3: buscarPublicadas() · 4: reseñas · 5: lista · 6: Mostrar muro / 6a: Muro vacío: Sé la primera en opinar.

### CU-05 — Contactar por WhatsApp
Actor: Cliente. Postcondición: chat abierto con mensaje contextual. Alterno: sin WhatsApp → número para copiar.
- Diagrama de clases: ![Diagrama de clases CU-05](<images/diagramas de clases del analisis/clases/CU-05-clases.png>)
- Diagrama de colaboración: ![Colaboración CU-05](<images/diagramas de clases del analisis/colaboracion/CU-05-colaboracion.png>)
- Mensajes principales: 1: Elige servicio · 2: Mostrar detalle · 3: Pulsa CTA · 4: construirLink() · 5: mensaje contextual con número configurable mediante `MELY_WHATSAPP_NUMERO` · 6: wa.me · 7: Abrir chat / 7a: Sin WhatsApp: copiar el número configurado.

### CU-06 — Eliminar reseña
Actor: Administradora. Postcondición: reseña no visible. El admin NO publica, aprueba ni edita reseñas. Alternos: credenciales inválidas, cancelación, error al borrar.
- Diagrama de clases: ![Diagrama de clases CU-06](<images/diagramas de clases del analisis/clases/CU-06-clases.png>)
- Diagrama de colaboración: ![Colaboración CU-06](<images/diagramas de clases del analisis/colaboracion/CU-06-colaboracion.png>)
- Mensajes principales: 1: Credenciales · 2: autenticar() · 3: buscarPorUsuario() · 4: administradora · 5: sesión ADMIN / 5a: Credenciales inválidas / 5b: Error de autenticación · 6: Panel · 7: listarReseñas() · 8: buscarTodas() · 9: buscarPorId() · 10: reseñas · 11: lista de reseñas · 12: Seleccionar · 13: confirmarEliminación() · 14: Aceptar / 14a: Cancelación · 15: borrar() · 16: deleteById() · 17: confirmación / 17a: Error al borrar · 18: refrescar · 19: Reseña no visible.

### CU-07 — Iniciar sesión
Actor: Administradora. Postcondición: sesión con rol ADMIN. Alternos: inválida, sesión ya activa.
- Diagrama de clases: ![Diagrama de clases CU-07](<images/diagramas de clases del analisis/clases/CU-07-clases.png>)
- Diagrama de colaboración: ![Colaboración CU-07](<images/diagramas de clases del analisis/colaboracion/CU-07-colaboracion.png>)
- Mensajes principales: 1: Entrar a /acceso (login discreto, sin usuario visible; footer `<a href="/acceso" className="footer-acceso">Mely Faciales</a>`) · 2: Mostrar formulario solo con clave · 3: Credenciales · 4: autenticar() · 5: buscarPorUsuario() · 6: resultado · 7: sesión ADMIN con redirect relativo saneado vía `volver` o `Referer` / 7a: Credenciales inválidas / 7b: Mensaje genérico / 7c: Sesión ya activa · 8: Panel protegido · 9: Logout POST /salir (CSRF) → 204.

### CU-08 — Gestionar servicios, opciones y precios sin volver a desplegar
Actor: Administradora. Postcondición: catálogo de servicios y opciones actualizado sin volver a desplegar. «Sobre mí» no se edita desde admin. Alternos: texto sin medios, nuevo video, video inválido, opción ajena al servicio (400 «La opción no pertenece al servicio»), eliminación definitiva de servicio (borrado físico con reseñas, media y bloqueo de huellas). Reglas vigentes: `incluye` o `opciones[]`, video o hasta 10 fotos, nunca ambos; `orden` interno y no editable en la UI.
- Diagrama de clases: ![Diagrama de clases CU-08](<images/diagramas de clases del analisis/clases/CU-08-clases.png>)
- Diagrama de colaboración: ![Colaboración CU-08](<images/diagramas de clases del analisis/colaboracion/CU-08-colaboracion.png>)
- Mensajes principales (el PNG conserva tratamientos y «Sobre mí» históricos): 1: Gestionar contenido · 2: obtener() · 3: buscar() · 4: servicio y opciones · 5: Mostrar formulario · 6: Formulario visible · 7: Modificar nombre, descripción, precio opcional, `incluye` u `opciones[]` y activo · 8: Solo texto: conservar medios · 9: guardarMedios() con video o hasta 10 fotos · 10: videoUrl/fotoUrls / 9a: Video inválido o ambos medios a la vez / 10a: Error de validación · 11: actualizar() · 12: guardado · 13: actualizado · 14: Confirmación / 14a: Error al guardar · 15: Catálogo actualizado. La baja del servicio es física (elimina también sus reseñas y media y bloquea sus `huella_persona` en `resena_huellas_bloqueadas`); quitar/desactivar una opción conserva su fila e ID.

## 5. Trazabilidad Modelo de CU → Modelo de Análisis
| CU | Clases que lo realizan |
|---|---|
| CU-01 | CI_Portada, CI_CatalogoServicios, CC_GestorServicios, CE_Servicio |
| CU-02 | CI_CatalogoServicios, CI_DetalleServicio, CC_GestorServicios, CE_Servicio, CE_Publicacion |
| CU-03 | CI_FormularioReseña, CC_GestorReseñas, CC_GestorMedios, CE_Servicio, CE_Reseña, CI_MuroReseñas |
| CU-04 | CI_MuroReseñas, CC_GestorReseñas, CE_Reseña |
| CU-05 | CI_DetalleServicio, CC_GestorWhatsApp, CI_WhatsApp |
| CU-06 | CI_Login, CI_PanelAdmin, CC_GestorAutenticación, CC_GestorReseñas, CE_Administradora, CE_Reseña, CI_MuroReseñas |
| CU-07 | CI_Login, CC_GestorAutenticación, CE_Administradora |
| CU-08 | CI_PanelAdmin, CC_GestorServicios, CC_GestorMedios, CE_Servicio |

## 6. Cobertura de escenarios
- [x] CU-01: catálogo, «Sobre mí» fijo y estado vacío (sin carrusel vigente)
- [x] CU-02: video / fotos / `incluye` / `opciones[]`; sin `?tratamiento=`
- [x] CU-03: 0..3 fotos / sin fotos / datos inválidos / huella o IP repetida / edición con token en 5 min
- [x] CU-04: muro con reseñas / muro vacío
- [x] CU-05: número configurable mediante `MELY_WHATSAPP_NUMERO` y mensaje según servicio / sin WhatsApp
- [x] CU-06: login válido e inválido / cancelación / error; admin solo elimina
- [x] CU-07: válida / inválida / ya activa; redirect saneado y logout 204
- [x] CU-08: servicios / opciones con ID estable / precios / video o fotos / error / eliminación definitiva con huella antiabuso; sin edición de «Sobre mí»

Sprint 1 está cerrado: CU-01, CU-02 y CU-04 en 4.2/6; CU-03 y CU-06 en 5A/6; CU-07 en 4.1; CU-08 en 5B/6. Los PNG conservan `CE_MicroServicio` y `CE_SobreMi` como historia: conservados en esquema pero no expuestos en la API/UI.

## 7. Conclusiones
- El Modelo de Análisis es un modelo de objetos conceptual que analiza los requisitos mediante su refinamiento y estructuración.
- Las clases del análisis son una abstracción de una o varias clases y/o subsistemas del diseño del sistema y se identifican como clase interfaz, control o entidad.
- Cada realización de caso de uso refleja cómo las clases de análisis colaboran entre sí para dar cobertura a TODOS los escenarios del caso de uso.

---

*Mely Faciales · Documentación oficial · Sprint 1 cerrado · Actualizado: 2026-12-21*
