# Modelado de aplicaciones web

> **Resumen ejecutivo.** Estereotipos web y realización web de CU-07 de Mely Faciales. Sprint 1 cerrado con 1, 2, 3, 4.1, 4.2, 5A, 5B y 6 Done e incrementos «Resultados» (V7), «Eliminación definitiva y huella antiabuso» (V8) y «Media por opción» (V9); backend 233 pruebas JUnit 5 y frontend 52 pruebas Vitest en verde. Despliegue pendiente para Sprint 2. Los PNG conservan el carrusel de tratamientos y nombres históricos; no hay deep link `?tratamiento=` ni edición de «Sobre mí» desde admin en la API/UI vigente.

| Campo | Valor |
|---|---|
| Versión | 1.1 |
| Estado | Aprobado para Sprint 0; Sprint 1 cerrado (1, 2, 3, 4.1, 4.2, 5A, 5B y 6 Done); despliegue pendiente para Sprint 2 |
| Verificación | Backend 233 pruebas JUnit 5 en verde (`mvn -B test`); frontend 52 pruebas Vitest en verde (`npm test -- --run`) y `npm run build` OK |
| Actualizado | 2026-12-21 |
| Autor | Erin Nodarse |
| Gestión | Scrum |
| Modelado | UML |
| Sprint | 0 |

← [Modelo de diseño](03-modelo-de-diseno.md) · [Realizaciones](04-realizaciones-de-caso-de-uso.md) · [Arquitectura](05-descripcion-de-la-arquitectura.md)

## 1. Modelado de aplicaciones web
La web de Mely Faciales se modela con la extensión UML para aplicaciones web. Las clases interfaz, control y entidad del análisis se refinan como páginas cliente, páginas servidor y entidades proveedoras de información.

### 1.1 Mapa de navegación
![Mapa de navegación](<images/modelado-de-aplicaciones-web/mapa-navegacion-web.png>)

El PNG del mapa conserva cuatro niveles de profundidad con «Sobre mí» y el carrusel de tratamientos como historia; el mapa vigente muestra Inicio con «Sobre mí» fijo, Catálogo con tarjetas de servicio y Muro, Detalle con `incluye` u `opciones[]`, Formulario de reseña con edición por token y Panel de administración con CRUD de servicios y borrado de reseñas. No hay carrusel global de tratamientos, deep link `?tratamiento=` ni edición de «Sobre mí» desde admin. Nota de incremento: el menú público vigente es `Inicio | Servicios | Resultados | Reseñas` y la ruta `/resultados` muestra las evoluciones administradas por la dueña (sin nombre de clienta). El detalle enlaza con WhatsApp mediante deep link HTTPS con número configurable mediante `MELY_WHATSAPP_NUMERO`. Nota de implementación (4.1, CU-07): `sp_Login` corresponde a la ruta discreta `/acceso` (no enlazada desde el sitio público; footer exacto `<a href="/acceso" className="footer-acceso">Mely Faciales</a>`), sin usuario visible; `sp_Auth` se materializa como `AutenticacionMely` (provider de Spring Security) detrás del `POST /acceso`, con CSRF y redirect relativo saneado vía `volver` o `Referer`; `sp_PanelAdmin` corresponde a `/panel`, protegido por rol ADMIN; el logout es POST `/salir` → 204. Los PNG conservan los nombres de diseño.

### 1.2 Guía de estilos
| Elemento | Definición |
|---|---|
| Identidad visual | Rosa/skincare cálido: primario `#F8BBD0`, superficie `#FCE4EC`, texto `#424242` |
| Tipografía | `Inter`, con fallback `system-ui`; jerarquía clara de títulos y cuerpo |
| Componentes | Botones redondeados, tarjetas con sombra suave y micro-videos en bucle y silenciados |
| Diseño | Mobile-first desde 320 px, navegación por teclado y contraste AA |
| Contenido | Español neutro; textos alternativos en todas las imágenes |

### 1.3 Estereotipos y relaciones web
| Elemento | Estereotipo | Uso en Mely Faciales | Prefijo |
|---|---|---|---|
| Página cliente | `<<ClientPage>>` | Pantallas React renderizadas en el navegador | `cl_` |
| Página servidor | `<<ServerPage>>` | Recursos REST que construyen datos y redirigen | `sp_` |
| Formulario | `<<Form>>` | Formulario de login y formulario de reseña | `Form_` |
| Construcción | `<<Build>>` | De página servidora a página cliente | — |
| Hipervínculo | hipervínculo | De página cliente a otra página cliente | — |
| Envío | `<<submit>>` | De formulario a página servidora | — |
| Redirección | `<<redirect>>` | De página servidora a página servidora | — |
| Inclusión | `<<include>>` | Reutilización de comportamiento servidor | — |

Las marcas «Build», «submit» y «redirect» en los diagramas son la forma textual de los estereotipos `<<Build>>`, `<<submit>>` y `<<redirect>>`.

### 1.4 Realización web de CU-07 — Iniciar sesión
Esta vista web complementa, sin sustituir, la realización tecnológica de CU-07 en `docs/04-realizaciones-de-caso-de-uso.md`.

**Clases del diseño web:** ![Clases web CU-07](<images/modelado-de-aplicaciones-web/CU-07-clases-web.png>)

**Secuencia web:** ![Secuencia web CU-07](<images/modelado-de-aplicaciones-web/CU-07-colaboracion-web.png>)

- `cl_Inicio` solo enlaza con `cl_Login` desde el footer discreto; `sp_Login` construye la página cliente con `<<Build>>`; `Form_Login` envía la clave (sin usuario visible) a `sp_Auth` con `<<submit>>` y CSRF `X-XSRF-TOKEN`; `sp_Auth` delega en `AuthService` y redirige a `sp_PanelAdmin` con `<<redirect>>`, que construye `cl_PanelAdmin`. El destino es relativo al origen y se sanea mediante `volver` o `Referer`; logout POST `/salir` → 204.
- Flujos alternos: credenciales inválidas redirigen a `/acceso?error` con mensaje genérico (y `volver` saneado si aplica); sesión ya activa muestra el mensaje correspondiente. En `/api/**` las respuestas son 401/403 JSON con clave `mensaje`; los 302 se reservan a páginas HTML.

> Nota (2026-12-21): 4.2 implementó la API pública de lectura (catálogo/detalle/muro); 5A implementó la escritura/edición segura de reseñas; 5B implementó la gestión admin de servicios (sin «Sobre mí»); 6 cerró la SPA pública. Despliegue pendiente para Sprint 2.
