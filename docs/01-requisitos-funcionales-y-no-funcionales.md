# Extracción de requisitos funcionales y no funcionales

> **Resumen ejecutivo.** Se identifican 12 requisitos funcionales y 10 no funcionales para la web publicitaria de Mely Faciales. Son la entrada al modelado UML del proyecto y se planifican en `SPRINTBOARD.md` bajo Scrum. El alcance nuevo de tratamientos, precios, contenido «Sobre mí» y foto obligatoria queda marcado como lectura implementada en 4.2; CRUD/foto/UI en 5B/6.

| Campo | Valor |
|---|---|
| Versi�n | 1.3 |
| Estado | Aprobado para Sprint 0; 4.2 cerrada (API lectura); 5A implementada; 5B y 6 pendientes |
| Actualizado | 2026-12-10 |
| Autor | Erin Nodarse |
| Gestión | Scrum |
| Modelado | UML |
| Sprint | 0 |

## 1. Propósito
Documentar qué debe hacer la web de Mely Faciales (requisitos funcionales) y cómo debe comportarse (requisitos no funcionales), como entrada al Modelo de Casos de Uso del Sistema y al Modelo de Análisis del proyecto.


Estado 4.2 (API pública de lectura): RF-01, RF-02, RF-04, RF-09, RF-10, RF-11 y RF-12 implementados en la construcción 4.2 (endpoints GET de catálogo/detalle/muro); la gestión/admin (RF-05..RF-08) y el envío/publicación cliente (RF-03) quedan pendientes.

Estado 4.2 (API pública de lectura): RF-01, RF-02, RF-04, RF-09, RF-10, RF-11 y RF-12 implementados en la construcción 4.2 (endpoints GET de catálogo/detalle/muro); la gestión/admin (RF-05..RF-08) y el envío/publicación cliente (RF-03) quedan pendientes.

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
- WhatsApp: número confirmado de Mely, +5355795510; deep link https://wa.me/5355795510?text=...
- Logo y paleta exacta pendientes: rosa/skincare como línea base.
- Lista definitiva de servicios, tratamientos y precios pendiente de confirmación.
- Contenido inicial de «Sobre mí» (dirección, frase y foto) pendiente de confirmación.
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
| RF-02 | Mostrar detalle de servicio con micro-video de 5-10 s y descripción completa | Cliente | Must | Video en bucle y silenciado; si no hay video, se muestra imagen de portada |
| RF-03 | Permitir publicar reseña con nombre, servicio, valoración 1-5, comentario y foto obligatoria | Cliente | Must | La reseña se publica de inmediato con estado PUBLICADA; foto ausente o inválida y datos inválidos muestran error. API 5A implementada (UI cliente pendiente). La foto es obligatoria porque no hay registro de usuarios que permita verificar la identidad de la clienta |
| RF-04 | Mostrar el muro de reseñas | Cliente | Must | Se ven foto, valoración, comentario y servicio; si está vacío, mensaje "Sé la primera en opinar" |
| RF-05 | Generar enlace de WhatsApp con mensaje contextual según servicio | Cliente | Must | https://wa.me/5355795510?text=... con el nombre del servicio |
| RF-06 | Permitir a la administradora eliminar reseñas | Administradora | Must | Requiere sesión; la reseña desaparece del muro tras borrarla. API 5A implementada (UI admin pendiente) |
| RF-07 | Autenticar a las administradoras | Administradora | Must | Usuario y clave válidos → rol ADMIN; inválidos → mensaje de error |
| RF-08 | Permitir a la administradora gestionar servicios, tratamientos, precios y contenido «Sobre mí» sin volver a desplegar | Administradora | Should | Alta, edición y baja lógica de servicios y tratamientos; cambio de precio y de «Sobre mí» se reflejan sin redesplegar. La baja de un servicio conserva sus reseñas con `activo = false` |
| RF-09 | Mostrar galería de publicaciones (fotos y videos cortos con descripción) | Cliente | Should | Grid/mosaico de publicaciones |
| RF-10 | Mostrar «Sobre mí» como primer bloque de la página | Cliente | Must | Dirección, frase y foto opcional visibles antes del catálogo |
| RF-11 | Mostrar los tratamientos del carrusel con nombre, descripción breve, micro-video y orden | Cliente | Must | Solo se muestran tratamientos activos, ordenados por el campo `orden` |
| RF-12 | Mostrar el servicio grande desplegable con los tratamientos que lo componen | Cliente | Should | Al desplegar un servicio se listan los tratamientos asociados mediante la relación N:M |

## 6. Requisitos no funcionales (RNF)
| ID | Requisito | Medida / criterio |
|---|---|---|
| RNF-01 | Rendimiento | Carga inicial < 2 s en móvil con conexión normal |
| RNF-02 | Responsive | Diseño mobile-first, usable en 320 px de ancho |
| RNF-03 | Accesibilidad | Contraste AA, textos alternativos en imágenes, navegación por teclado |
| RNF-04 | SEO local | Títulos, meta descripción y Open Graph; palabras clave por servicio |
| RNF-05 | Seguridad | HTTPS, validación de entradas, campo señuelo (honeypot) oculto sin CAPTCHA y endpoints de admin protegidos |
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

RF-10, RF-11 y RF-12: lectura implementada en 4.2; gestión de catálogo pendiente en 5B y UI en 6.

## 8. Requisitos excluidos explícitamente
- Sistema de agenda o reserva de citas (fuera de alcance en esta fase).
- Pasarela de pagos.
- Notificaciones por correo.
- Aprobación previa de reseñas (se publican directo; solo borrado posterior).
- Perfiles, servicios o identidades visuales de una segunda estilista (fuera de alcance).

---

*Mely Faciales · Documentación oficial · Sprint 0 · Actualizado: 2026-12-03*
