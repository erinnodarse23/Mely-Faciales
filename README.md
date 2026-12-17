# Mely Faciales

[![Repo](https://img.shields.io/badge/GitHub-Mely--Faciales-181717?logo=github)](https://github.com/erinnodarse23/Mely-Faciales)
[![Portafolio](https://img.shields.io/badge/Portafolio-erinnodarse.vercel.app-3b82f6?logo=vercel)](https://erinnodarse.vercel.app)
[![Estado](https://img.shields.io/badge/Estado-Sprint%201%20en%20curso-0ea5e9)](#estado-del-proyecto)
[![Stack](https://img.shields.io/badge/Stack-Java%20%2B%20React-0ea5e9)](#stack-previsto)

Web publicitaria para **Mely Faciales**: catálogo de servicios faciales con video por servicio, bloque «Incluye», opciones variantes, galería, muro de reseñas de clientas y contacto directo por WhatsApp. Sin sistema de citas: las citas se gestionan manualmente por WhatsApp.

## Estado del proyecto
Documentación de definición completada en Sprint 0 (requisitos, análisis y diseño). Sprint 1 en curso: construcciones 1 a 3, 4.1 (login web real de CU-07 en `/acceso`, panel `/panel` protegido por rol ADMIN, CSRF activo y límite de intentos por IP), 4.2 (API pública de lectura: catálogo, detalle, muro y reseña por id), 5A (publicar/eliminar reseña con foto) y 5B (CRUD/admin de catálogo, errores JSON unificados en `mensaje`) completadas, con 132 pruebas JUnit 5 en verde. La construcción 6 usa una SPA React en `frontend/` con rutas `/`, `/servicios` y `/resenas`; la home muestra «Sobre mí» como contenido fijo y `/servicios` muestra tarjetas por servicio con video, «Incluye» y opciones embebidas sobre el contrato de listado de servicios activos, con 10 pruebas Vitest en verde. La parte admin queda para el siguiente incremento.

## Alcance de las construcciones 4 y 5 (lectura 4.2 reestructurada)
- `Servicio`: nombre, descripción, `incluye` (texto multilínea convertido en lista), precio opcional, imagen opcional, video opcional (uno por servicio), orden, activo y `opciones[]` embebidas.
- `ServicioOpcion`: nombre, descripción, `incluye`, orden y activo; comparte el video del servicio y no tiene video propio.
- Alta, edición y baja lógica de servicios, con precio y medios opcionales conservados cuando se omiten.
- `Resena.fotoUrl` obligatoria, porque no hay registro de usuarios.
- Contenido «Sobre mí» fijo en el frontend, sin foto ni dependencia de base de datos; la entidad y la tabla `sobre_mi` se conservan en el modelo, pero ya no se exponen ni se editan desde la API.
- `GET /api/servicios` devuelve un arreglo JSON de servicios activos (`List<ServicioResumenResponse>`), sin `sobreMi`; no existen entidad, endpoints ni carrusel global de microservicios/tratamientos. El detalle público solo expone opciones activas.

## Equipo
- **Product Owner:** Mely (dueña del negocio) + Erin Nodarse (responsable técnico).
- **Scrum Master / equipo de desarrollo:** Erin Nodarse.

## Stack previsto
- Backend: Java 25 LTS + Spring Boot 4.1 (API REST, Spring Security, Spring Data JPA).
- Frontend: React + TypeScript + Vite + Tailwind CSS (identidad visual única: rosa/skincare).
- Persistencia: PostgreSQL.
- Despliegue: por definir en un ADR posterior.

## Estructura del repositorio
- `backend/` — proyecto Maven del servidor (Java 25 LTS + Spring Boot 4.1).
- `backend/src/main/java/com/melyfaciales/` - paquetes de implementación: `controller` (con `controller.advice` para el manejo centralizado de excepciones), `dto`, `service` (con `service.exception`), `repository`, `infrastructure` (con `infrastructure.exception` e `infrastructure.security`) y `domain`. Implementa seguridad web (`SecurityConfig`, `AutenticacionMely`, `IntentosAcceso`, handlers JSON 401/403 para `/api/**`), autenticación/login CU-07, API pública de lectura (4.2), reseñas (5A) y gestión admin de servicios (5B). La clase `MelyFacialesApplication` permanece en `com.melyfaciales`.
- `frontend/` - cliente React/Vite de la UI pública (Construcción 6, MVP); ver `frontend/README.md`.
- `docs/01-requisitos-funcionales-y-no-funcionales.md` — extracción de requisitos.
- `docs/02-modelo-de-analisis.md` — modelo de análisis UML y referencia a diagramas.
- `docs/03-modelo-de-diseno.md` — modelo de diseño UML y referencia a diagramas.
- `docs/04-realizaciones-de-caso-de-uso.md` — las 8 realizaciones de caso de uso del diseño.
- `docs/05-descripcion-de-la-arquitectura.md` — modelo de despliegue y mecanismos de diseño.
- `docs/06-modelado-de-aplicaciones-web.md` — estereotipos web y realización web de CU-07.
- `docs/07-patrones-de-diseno.md` — patrones aplicados y criterio de selección.
- `docs/08-diseno-de-la-base-de-datos.md` — mapeo objeto-relacional y modelo relacional.
- `docs/09-modelo-de-implementacion.md` — modelo de implementación, paquetes y componentes.
- `docs/10-plan-de-integracion.md` — plan de construcciones de los ocho casos de uso.
- `docs/11-gestion-de-la-calidad-y-pruebas.md` — gestión de la calidad, estrategia de pruebas, caja negra y caja blanca.
- `docs/12-organizacion-y-roles-del-proyecto.md` — roles de gestión aplicados al proyecto.
- `docs/13-fundamentos-de-gestion-de-proyectos.md` — Interesados, grupos de proceso y áreas de conocimiento.
- `docs/14-modelos-de-mejora-de-proceso.md` — CMMI, PSP, TSP y MCDAI aplicados al proyecto.
- `docs/15-planificacion-monitoreo-y-control.md` — planeación, integración, monitoreo y control aplicados al proyecto.
- `docs/16-gestion-de-la-configuracion.md` — gestión de la configuración, líneas base y control de cambios.
- `docs/17-buenas-practicas-de-desarrollo-personal.md` — prácticas individuales de registro, estimación, revisión y mejora continua.
- `docs/18-buenas-practicas-de-metodos-agiles.md` — prácticas ágiles, ceremonias, historias de usuario y mejora continua.
- `docs/images/diagramas de clases del analisis/` — imágenes de los diagramas.
- `docs/images/modelo-de-diseno/` — 5 diagramas del documento 03.
- `docs/images/realizaciones-de-caso-de-uso/` — 16 diagramas del documento 04.
- `docs/images/descripcion-de-la-arquitectura/` — 2 diagramas del documento 05.
- `docs/images/modelado-de-aplicaciones-web/` — 3 diagramas del documento 06.
- `docs/images/patrones-de-diseno/` — 1 diagrama del documento 07.
- `docs/images/base-de-datos/` — 2 diagramas del documento 08.
- `docs/images/modelo-de-implementacion/` — 2 diagramas del documento 09.
- `docs/images/gestion-de-la-calidad-y-pruebas/` — 4 diagramas del documento 11.
- `docs/images/fundamentos-de-gestion-de-proyectos/` — 1 diagrama del documento 13.
- `docs/images/modelos-de-mejora-de-proceso/` — 1 diagrama del documento 14.
- `docs/images/planificacion-y-control/` — 4 diagramas del documento 15.
- `docs/images/gestion-de-la-configuracion/` — 3 diagramas del documento 16.
- `docs/images/buenas-practicas-de-desarrollo-personal/` — 3 diagramas del documento 17.
- `docs/images/buenas-practicas-de-metodos-agiles/` — 3 diagramas del documento 18.
- `SPRINTBOARD.md` — planificación Scrum.
- `CHANGELOG.md` — historial de cambios.

## Ejecución local del backend
```bash
cd backend
mvn spring-boot:run
```
Requiere PostgreSQL corriendo en `localhost:5432` con la base `mely_faciales` existente. `application.properties` define `spring.profiles.default=local`, así que el perfil `local` se activa automáticamente: aporta la conexión de desarrollo, la clave admin local (`MELY_ADMIN_CLAVE` con valor por defecto `admin-local`, solo desarrollo) y CORS para `http://localhost:5173`. Las pruebas usan H2 y no necesitan PostgreSQL.

Para generar enlaces de WhatsApp, define la variable de entorno `MELY_WHATSAPP_NUMERO`; el número no se versiona en `backend/src`.
Para la autenticación de administradoras (CU-07), el entorno local usa `MELY_ADMIN_USUARIO` (por defecto `mely`) y `MELY_ADMIN_CLAVE` (por defecto `admin-local`, solo desarrollo). Cualquier valor puede sobreescribirse con variables `MELY_*`; no incluyas contraseñas reales en archivos versionados. El login web está en la ruta discreta `/acceso` (no enlazada desde el sitio público): la ruta discreta es una medida de UX; la protección real es una clave fuerte + HTTPS + límite de intentos. En despliegue con HTTPS configura `MELY_COOKIE_SECURE=true`. Si cambias `MELY_ADMIN_USUARIO`, crea/ajusta manualmente la fila correspondiente en `administradoras` (el `data.sql` solo siembra el usuario por defecto `mely`).

Verificación (construcciones 1 a 3, 4.1, 4.2, 5A y 5B):
`bash
cd backend
mvn test
mvn -DskipTests package
`
`mvn test` ejecuta 132 pruebas JUnit 5 en verde, adaptadas al contrato de listado de servicios activos y al contenido fijo de «Sobre mí», y `mvn -DskipTests package` genera el único artefacto `backend/target/mely-faciales.jar`. En `frontend/`, `npm test` ejecuta 10 pruebas Vitest y `npm run build` genera `frontend/dist/`.

## Enlaces
- Repositorio: https://github.com/erinnodarse23/Mely-Faciales.git
- Portafolio del autor: https://erinnodarse.vercel.app
- GitHub del autor: https://github.com/erinnodarse23

---

*Mely Faciales · Documentación oficial · Sprint 1 · Actualizado: 2026-12-05*
