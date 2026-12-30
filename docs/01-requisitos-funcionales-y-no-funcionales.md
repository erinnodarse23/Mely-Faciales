# Extracción de requisitos funcionales y no funcionales

> **Resumen ejecutivo.** Se identifican 12 requisitos funcionales y 10 no funcionales para la web publicitaria de Mely Faciales. Son la entrada al modelado UML del proyecto y se planifican en `SPRINTBOARD.md` bajo Scrum. Sprint 1 está cerrado con las construcciones 1, 2, 3, 4.1, 4.2, 5A, 5B y 6 Done e incrementos «Resultados» (V7), «Eliminación definitiva y huella antiabuso» (V8) y «Media por opción» (V9): catálogo de servicios con media solo por opción (1 video o hasta 3 fotos) y servicio común intacto (video o hasta 10 fotos), reseñas con foto opcional, administración de servicios y SPA pública; el despliegue queda para Sprint 2. El carrusel global de tratamientos, el deep link `?tratamiento=` y la edición de «Sobre mí» desde admin son históricos/no vigentes.

| Campo | Valor |
|---|---|
| Versión | 1.3 |
| Estado | Aprobado para Sprint 0; Sprint 1 cerrado (1, 2, 3, 4.1, 4.2, 5A, 5B y 6 Done); despliegue pendiente para Sprint 2 |
| Verificación | Backend 236 pruebas JUnit 5 en verde (`mvn -B test`); frontend 54 pruebas Vitest en verde (`npm test -- --run`) y `npm run build` OK |
| Actualizado | 2026-12-21 |
| Autor | Erin Nodarse |
| Gestión | Scrum |
| Modelado | UML |
| Sprint | 0 |

## 1. Propósito
Documentar qué debe hacer la web de Mely Faciales (requisitos funcionales) y cómo debe comportarse (requisitos no funcionales), como entrada al Modelo de Casos de Uso del Sistema y al Modelo de Análisis del proyecto.


Estado vigente: RF-01 a RF-08 y RF-10 están implementados en el alcance cerrado de Sprint 1; RF-09 se mantiene como galería de publicaciones asociada al detalle del servicio. RF-11 y RF-12 son requisitos históricos del carrusel/tratamientos: `MicroServicio`/`servicio_microservicio` se conservan en esquema pero no se exponen en la API/UI.

## 2. Técnicas de extracción utilizadas
- **Entrevistas** con Mely (voz del negocio): servicios que ofrece, estilo visual, forma de contacto.
- **Observación** del flujo actual: las citas se gestionan manualmente por WhatsApp.
- **Revisión documental:** prácticas de modelado UML y decisiones del Product Owner.
- **Prototipado conceptual:** una sola identidad visual rosa/skincare, alineada con los tratamientos faciales.

## 3. Interesados y actores
| Rol | Interés |
|---|---|
| Cliente | Ver servicios, opinar, contactar rápido |
| Mely | Publicidad de limpiezas faciales y tratamientos; borrar reseñas |
| Erin Nodarse | Entregar, mantener y mostrar el proyecto en su portafolio |

Actores del sistema: **Cliente** (primario), **Administradora** = Mely (secundario), **WhatsApp** (sistema externo).

## 4. Supuestos y datos pendientes
- WhatsApp: número configurable mediante `MELY_WHATSAPP_NUMERO`; no se versionan números literales.
- Logo, `favicon`, `og-image` y paleta rosa/skincare implementados; imágenes decorativas del hero (`hero-facial.webp`) y del fondo (`banner-skincare.webp`) aprobadas por la clienta. Único pendiente visual: la foto real de Mely para `FOTO_SOBRE_MI` en «Sobre mí».
- Catálogo vigente: servicios con nombre, descripción, precio opcional, activo, `incluye` **o** `opciones[]` (nunca ambos), video **o** hasta 10 fotos (nunca ambos); `orden` es interno.
- Contenido «Sobre mí» fijo en la SPA; la tabla `sobre_mi` se conserva en esquema pero no se expone ni se edita desde la API/UI.
- Idioma: español neutro. Sin moneda definida todavía.

## 5. Requisitos funcionales (RF)
Prioridad: MoSCoW (Must / Should / Could).

| Prioridad | Significado |
|---|---|
| Must | Imprescindible para el MVP |
| Should | Importante; se planifica en Sprint 1 cuando la capacidad lo permite |
| Could | Deseable si hay capacidad |

| ID | Requisito | Actor | Prioridad | Criterios de aceptación |
|---|---|---|---|---|
| RF-01 | Mostrar el catálogo de servicios de faciales | Cliente | Must | Se listan los servicios activos; los inactivos no se muestran |
| RF-02 | Mostrar detalle de servicio con micro-video de 5-10 s, descripción completa, `incluye` o `opciones[]` | Cliente | Must | Video en bucle y silenciado, o hasta 10 fotos; nunca ambos. Sin video, la imagen se deriva de la primera foto: no hay campo de portada cargada por admin. `orden` es interno y no editable |
| RF-03 | Publicar y editar reseña con nombre, apellidos, servicios/opciones, valoración 1-5, comentario y foto opcional (0..3) | Cliente | Must | Publicación inmediata con estado PUBLICADA; varias servicios y opciones por reseña; una reseña por persona (huella) e IP con el mensaje exacto «Solo se permite una reseña por persona.». Edición de TODOS los campos solo durante 5 minutos desde la publicación mediante token seguro |
| RF-04 | Mostrar el muro de reseñas | Cliente | Must | Se ven las fotos opcionales, valoración, comentario y servicios; si está vacío, mensaje "Sé la primera en opinar" |
| RF-05 | Generar enlace de WhatsApp con mensaje contextual según servicio | Cliente | Must | Deep link HTTPS construido con el número configurable mediante `MELY_WHATSAPP_NUMERO` y el nombre del servicio |
| RF-06 | Permitir a la administradora eliminar reseñas | Administradora | Must | Requiere sesión; la reseña desaparece del muro tras borrarla. El admin NO publica, aprueba ni edita reseñas |
| RF-07 | Autenticar a las administradoras | Administradora | Must | Usuario y clave válidos → rol ADMIN; inválidos → mensaje de error. Login discreto en `/acceso` sin usuario visible, CSRF en POST/PUT/DELETE, redirect relativo saneado vía `volver` o `Referer` y logout POST `/salir` → 204 |
| RF-08 | Gestionar servicios y opciones sin volver a desplegar | Administradora | Should | Alta, edición y eliminación definitiva de servicios (borrado físico del servicio, sus opciones, fotos, publicaciones y reseñas con sus archivos de media, registrando las `huella_persona` de esas reseñas en `resena_huellas_bloqueadas` para impedir nuevas reseñas de esas personas). Tipos «Servicio común» (`incluye`) y «Servicio con opciones» (`opciones[]`), nunca ambos; video o hasta 10 fotos, nunca ambos; precio opcional. Opciones con ID estable: al quitar/desactivar una opción se conserva la fila y su ID; un ID ajeno responde 400 «La opción no pertenece al servicio». No se edita «Sobre mí» desde admin |
| RF-09 | Mostrar galería de publicaciones (fotos y videos cortos con descripción) | Cliente | Should | Grid/mosaico de publicaciones; `publicaciones` se conserva asociada al detalle del servicio |
| RF-10 | Mostrar «Sobre mí» como primer bloque de la página | Cliente | Must | Bloque fijo del frontend con dirección, frase y foto opcional; la tabla `sobre_mi` se conserva en esquema pero no se expone en la API/UI |
| RF-11 | Mostrar los tratamientos del carrusel con nombre, descripción breve, micro-video y orden | Cliente | Must | **Histórico/no vigente:** no hay carrusel global de tratamientos ni deep link `?tratamiento=`; `MicroServicio`/`servicio_microservicio` se conservan en esquema pero no se exponen en la API/UI |
| RF-12 | Mostrar el servicio grande desplegable con los tratamientos que lo componen | Cliente | Should | **Histórico/no vigente:** las variantes vigentes son `opciones[]` dentro del servicio, con ID estable y exclusividad con `incluye`; la relación N:M con `MicroServicio` se conserva en esquema pero no se expone en la API/UI |

## 6. Requisitos no funcionales (RNF)
| ID | Requisito | Medida / criterio |
|---|---|---|
| RNF-01 | Rendimiento | Carga inicial < 2 s en móvil con conexión normal |
| RNF-02 | Responsive | Diseño mobile-first, usable en 320 px de ancho |
| RNF-03 | Accesibilidad | Contraste AA, textos alternativos en imágenes, navegación por teclado |
| RNF-04 | SEO local | Títulos, meta descripción y Open Graph; palabras clave por servicio |
| RNF-05 | Seguridad | HTTPS, validación de entradas, campo señuelo (honeypot) oculto sin CAPTCHA, endpoints de admin protegidos, CSRF con `X-XSRF-TOKEN` en POST/PUT/DELETE, acceso discreto y redirect relativo saneado |
| RNF-06 | Escalabilidad y cambio | El contenido vive en base de datos; cambiar texto/video no requiere volver a desplegar |
| RNF-07 | Disponibilidad | Sin cold starts visibles en la web (decisión de despliegue en ADR posterior) |
| RNF-08 | Mantenibilidad | Arquitectura en capas y documentación oficial actualizada |
| RNF-09 | Almacenamiento de medios | Interfaz abstracta de almacenamiento para fotos/videos, sustituible sin tocar el resto |
| RNF-10 | Idioma | Español neutro en toda la interfaz y documentación |

## 7. Trazabilidad RF → CU → Sprint
| RF | Caso de uso | Sprint | Construcción prevista |
|---|---|---|---|
| RF-01 | CU-01 | 1 | 4 |
| RF-02 | CU-02 | 1 | 4 |
| RF-03 | CU-03 | 1 | 5 |
| RF-04 | CU-04 | 1 | 4 |
| RF-05 | CU-05 | 1 | 2 |
| RF-06 | CU-06 | 1 | 5 |
| RF-07 | CU-07 | 1 | 3 |
| RF-08 | CU-08 | 1 | 5 |
| RF-09 | CU-01 / CU-02 | 1 | 4 |
| RF-10 | CU-01 / CU-08 | 1 | 4 y 5 |
| RF-11 | CU-01 / CU-08 | 1 | 4 y 5 |
| RF-12 | CU-02 / CU-08 | 1 | 4 y 5 |

RF-01 a RF-08 y RF-10: implementados y verificados en Sprint 1 (236 pruebas JUnit 5 y 54 pruebas Vitest en verde). RF-11 y RF-12 permanecen como trazabilidad histórica: `MicroServicio`/`servicio_microservicio` se conservan en esquema pero no se exponen en la API/UI.

## 8. Requisitos excluidos explícitamente
- Sistema de agenda o reserva de citas (fuera de alcance en esta fase).
- Pasarela de pagos.
- Notificaciones por correo.
- Aprobación, publicación o edición de reseñas desde admin (el admin solo elimina; la clienta edita sus campos durante 5 minutos con token seguro).
- Foto obligatoria en reseñas (es opcional, 0..3) e imagen de portada cargada por admin (se deriva de la primera foto del servicio).
- Carrusel global de tratamientos y deep link `?tratamiento=` (históricos/no vigentes).
- Edición de «Sobre mí» desde admin (bloque fijo; la tabla se conserva en esquema pero no se expone en la API/UI).
- Perfiles, servicios o identidades visuales de una segunda estilista (fuera de alcance).

---

*Mely Faciales · Documentación oficial · Sprint 1 cerrado · Actualizado: 2026-12-21*
