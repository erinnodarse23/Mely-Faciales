# Descripción de la arquitectura

> **Resumen ejecutivo.** Modelo de despliegue y mecanismos de diseño de Mely Faciales. Sprint 1 cerrado con 1, 2, 3, 4.1, 4.2, 5A, 5B y 6 Done e incrementos «Resultados» (V7), «Eliminación definitiva y huella antiabuso» (V8) y «Media por opción» (V9): servicios con `incluye` o `opciones[]`, servicio común con video o hasta 10 fotos y servicio con opciones con media solo por opción (1 video o hasta 3 fotos, excluyentes, sin media general), precio opcional, reseñas con foto opcional (0..3), administración de servicios y SPA pública. Backend 236 pruebas JUnit 5 y frontend 54 pruebas Vitest en verde; despliegue pendiente para Sprint 2. `MicroServicio`/`servicio_microservicio` y `sobre_mi` se conservan en esquema pero no se exponen en la API/UI vigente.

| Campo | Valor |
|---|---|
| Versión | 1.1 |
| Estado | Aprobado para Sprint 0; Sprint 1 cerrado (1, 2, 3, 4.1, 4.2, 5A, 5B y 6 Done); despliegue pendiente para Sprint 2 |
| Verificación | Backend 236 pruebas JUnit 5 en verde (`mvn -B test`); frontend 54 pruebas Vitest en verde (`npm test -- --run`) y `npm run build` OK |
| Actualizado | 2026-12-21 |
| Autor | Erin Nodarse |
| Gestión | Scrum |
| Modelado | UML |
| Sprint | 0 |

← [Modelo de diseño](03-modelo-de-diseno.md) · [Realizaciones](04-realizaciones-de-caso-de-uso.md) · [Modelado web](06-modelado-de-aplicaciones-web.md)

## 1. Descripción de la arquitectura
La vista de arquitectura describe el modelo de despliegue, la asignación de los componentes a los nodos y los mecanismos de diseño que homogeneízan la implementación.

### 1.1 Requisitos de distribución y configuración de red
- La aplicación es web pública: cliente móvil o escritorio con navegador, sin instalación.
- El frontend se sirve como sitio estático por HTTPS desde el mismo origen que el backend en una VM siempre activa, para evitar cold starts (RNF-07). La decisión de alojamiento quedó registrada en el ADR de `deploy/GUIA-DESPLIEGUE.md`.
- PostgreSQL se despliega en el entorno del servidor de datos y solo es accesible por red interna; el puerto 5432 no se expone a Internet.
- Las fotos y los videos se guardan en un volumen del servidor de aplicaciones mediante `DiscoMediaStorage`, detrás de la interfaz `MediaStorage` (RNF-09).
- WhatsApp es un servicio externo: se emplea un deep link HTTPS, sin API de negocio ni credenciales.
- No se justifican enlaces redundantes en la configuración actual; su incorporación queda registrada para el ADR de despliegue.

La decisión operativa (ADR) es una **VM Oracle Cloud Always Free Ampere A1 con Ubuntu 24.04 y coste 0 USD/mes**, frente a una opción serverless o de PaaS de pago: así se evitan los cold starts de RNF-07 en un catálogo con reseñas que debe responder de inmediato y se mantiene un coste fijo nulo dentro de la capa gratuita. Se publica bajo el subdominio gratuito `melyfaciales.duckdns.org` con **Caddy + Let's Encrypt en un solo origen**: Caddy sirve `frontend/dist/` con SPA fallback y hace `reverse_proxy` de `/api/*`, `/acceso*`, `/salir*`, `/panel*` y `/media/*` hacia `127.0.0.1:8080`, evitando CORS entre orígenes. El dominio propio queda diferido si la clienta lo solicita. El ADR y el procedimiento paso a paso están en `deploy/GUIA-DESPLIEGUE.md`; el paquete de `deploy/` está preparado **sin ejecutar**, por lo que esta configuración todavía no está desplegada.

### 1.2 Modelo de despliegue
![Modelo de despliegue](<images/descripcion-de-la-arquitectura/modelo-despliegue-diseno.png>)

| Nodo | Propósito | Software | Hardware orientativo |
|---|---|---|---|
| Cliente | Navegar el catálogo, enviar reseñas y abrir WhatsApp | Navegador moderno en Android, iOS, Windows o Linux | 2 GB RAM y conexión a Internet |
| Servidor Web | Publicar el build estático del frontend | Servidor de archivos estáticos con HTTPS | Servicio gestionado, sin administración de sistema operativo |
| Servidor de Aplicaciones | Ejecutar la API REST, la lógica de negocio y el almacenamiento de medios | Linux, Java 25 LTS, Spring Boot 4.1, `DiscoMediaStorage` | 2 vCPU, 2 GB RAM, 20 GB SSD |
| Servidor de Datos | Almacenar `servicios`, `servicio_opciones`, `servicio_fotos`, `publicaciones`, `resenas`, `resena_fotos`, `resena_servicios`, `resena_opciones`, `resena_huellas_bloqueadas`, `administradoras`, `sobre_mi`, `resultado_casos` y `resultado_sesiones` | Linux, PostgreSQL | 2 vCPU, 4 GB RAM, 20 GB SSD |
| WhatsApp | Servicio externo de contacto | Aplicación WhatsApp en el dispositivo del cliente | Sin requisitos locales en el sistema |

Los protocolos entre nodos son HTTPS para cliente-servidor y para el deep link a WhatsApp, y JDBC sobre TCP 5432 entre la API y PostgreSQL.

### 1.3 Asignación de componentes a nodos
![Asignación de componentes](<images/descripcion-de-la-arquitectura/asignacion-componentes-diseno.png>)

| Nodo | Elementos lógicos asignados | Artefacto físico |
|---|---|---|
| Cliente | Componentes React y DTO de interfaz | Build del frontend en el navegador |
| Servidor Web | Interfaz de usuario estática | HTML, CSS y JavaScript generados por Vite |
| Servidor de Aplicaciones | `ServicioController`, `ServicioAdminController`, `ResenaController`, `ResultadoController`, `ResultadoAdminController`, `AdminController`, `CsrfController`, `AuthController`, servicios, repositorios y `MediaStorage`; CSRF `X-XSRF-TOKEN`, login discreto en `/acceso`, logout POST `/salir` → 204 y WhatsApp por `MELY_WHATSAPP_NUMERO` | `mely-faciales.jar` más volumen de medios |
| Servidor de Datos | Entidades `Servicio` (`incluye` o `opciones[]`, video o fotos, precio opcional), `Publicacion`, `Resena` (0..3 fotos, huella/IP/token), `ResenaHuellaBloqueada`, `ResultadoCaso`, `ResultadoSesion`, `Administradora`; `SobreMi`, `MicroServicio` y `servicio_microservicio` históricos | Esquema `mely_faciales` en PostgreSQL |

### 1.4 Mecanismos de diseño
| Mecanismo | Elementos del proyecto | Requisito atendido |
|---|---|---|
| Persistencia | Spring Data JPA, `ServicioRepository`, `ServicioOpcionRepository`, `ResenaRepository`, `PublicacionRepository`, `AdministradoraRepository`; `SobreMiRepository` histórico | RF-01 a RF-10, RNF-06 |
| Autorización | Spring Security (`SecurityConfig`), `AuthController`, `AutenticacionMely`, `IntentosAcceso`, `GestionIdentidad`/`AuthService`, rol ADMIN, CSRF `X-XSRF-TOKEN`, redirect saneado vía `volver` o `Referer` y logout POST `/salir` → 204 | RF-06, RF-07, RF-08, RNF-05 |
| Transacciones | `@Transactional` en `ResenaService` y `ServicioService` | Consistencia entre reseña o servicio y sus medios u opciones |
| Registro de trazas | Logging por solicitud con identificador de correlación | RNF-05, RNF-08 |
| Almacenamiento de medios | `MediaStorage` y `DiscoMediaStorage` para fotos/videos de servicios y 0..3 fotos de reseñas | RF-03, RF-08, RNF-09 |
| Generación de enlaces | `GeneradorEnlacesWhatsApp`, `WhatsAppLinkGenerator` con `MELY_WHATSAPP_NUMERO` | RF-05 |

Estos mecanismos refinan los mecanismos de análisis y se aplican de forma homogénea en todos los casos de uso. La lectura se implementó en 4.2; la publicación/edición de reseñas y la eliminación admin en 5A/6; la gestión de servicios y opciones en 5B; la SPA en 6. `MicroServicio`/`servicio_microservicio` y `sobre_mi` se conservan en esquema pero no se exponen en la API/UI; el despliegue queda pendiente para Sprint 2.

