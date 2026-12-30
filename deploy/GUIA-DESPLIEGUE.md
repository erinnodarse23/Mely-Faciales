# ADR operativo y guía de despliegue — Mely Faciales

> **Estado: paquete PREPARADO SIN EJECUTAR.** Ningún paso de esta guía se ha ejecutado desde el repositorio: no se ha creado VM, no se han abierto puertos, no se ha escrito `/etc` ni se han detenido o reiniciado los procesos locales. Los archivos de `deploy/` son plantillas con placeholders; no contienen claves, tokens ni IPs reales.

## 1. Decisión (ADR)

**Publicar en Oracle Cloud Always Free con una VM Ampere A1 (Ubuntu 24.04 LTS), subdominio gratuito `melyfaciales.duckdns.org` y Caddy + Let's Encrypt en un solo origen. Coste objetivo: 0 USD/mes.** El dominio propio queda diferido si la clienta lo solicita más adelante.

| Criterio | Oracle Always Free (elegido) | Render / Vercel (descartados) |
|---|---|---|
| Cold starts (RNF-07) | Ninguno: JVM y PostgreSQL residentes | Los planes gratuitos suspenden servicios y añaden arranques en frío visibles |
| Persistencia de BD y medios | PostgreSQL local + volumen persistente para `MELY_MEDIA_DIR` | BD gratuita efímera/limitada y sistema de archivos no persistente para subidas |
| Coste mensual | 0 USD dentro de la capa Always Free (4 OCPU / 24 GB RAM Ampere A1 y volumen de 20 GB) | 0 USD solo con limitaciones que comprometen disponibilidad o persistencia; persistencia real pasa a pago |
| Arquitectura | Un solo origen HTTPS: Caddy sirve la SPA y hace reverse proxy al backend | Requiere separar orígenes y configurar CORS/cookies para HTTPS |

La aplicación usa sesiones HTTP con cookie CSRF (`CookieCsrfTokenRepository`), `MELY_MEDIA_DIR` en disco local y PostgreSQL; por tanto una VM siempre activa es la opción que cumple RNF-07 y RNF-09 sin coste fijo. La topología queda documentada también en `docs/05-descripcion-de-la-arquitectura.md` y `README.md`.

```text
Cliente HTTPS (melyfaciales.duckdns.org)
        |
Caddy :80/:443 (Let's Encrypt, cabeceras de seguridad)
        |
        +-- SPA estatica: /var/www/mely-faciales/dist (try_files {path} /index.html)
        |
        +-- reverse_proxy 127.0.0.1:8080: /api/*, /acceso*, /salir*, /panel*, /media/*
                    |
            Spring Boot (mely-faciales.jar, SPRING_PROFILES_ACTIVE=prod)
                    |
            +-- PostgreSQL en localhost:5432 (no expuesto a Internet)
            +-- /var/lib/mely-faciales/media (fotos y videos)
```

## 2. Insumos pendientes de la usuaria (no versionar)

1. VM Oracle Cloud Always Free creada y su IP pública (la IP dinámica se publica por DuckDNS).
2. Token de DuckDNS del subdominio `melyfaciales.duckdns.org`.
3. Valores reales de `MELY_DB_URL`, `MELY_DB_USER`, `MELY_DB_PASSWORD`, `MELY_ADMIN_CLAVE`, `MELY_WHATSAPP_NUMERO` y `MELY_AUTH_INTENTOS`/`MELY_AUTH_BLOQUEO` si se ajustan.

## 3. Procedimiento paso a paso

### 3.1 VM y red
1. Crear una instancia **Ampere A1** con **Ubuntu 24.04 LTS** y volumen de arranque de **20 GB** en la capa Always Free; conservar la llave SSH privada fuera del repositorio.
2. En las reglas de ingress (NSG/Security List) abrir **80** y **443** para tráfico público; restringir SSH (22) al rango de la administradora. **No abrir 5432 ni 8080** a Internet.
3. Instalar Java **25** (el proyecto declara `<java.version>25</java.version>`; el `openjdk-21` de los repositorios de Ubuntu 24.04 no basta), PostgreSQL, Caddy y `curl`:
   - `sudo apt update`
   - `sudo apt install -y postgresql caddy curl`
   - Instalar `openjdk-25-jre-headless` desde el repositorio de Eclipse Temurin (Adoptium) y verificar `java -version`.

### 3.2 DuckDNS y actualización de IP
1. Crear el subdominio `melyfaciales` en DuckDNS y apuntarlo a la IP pública de la VM.
2. Guardar el token en `/etc/mely-duckdns.token` con `sudo chmod 600 /etc/mely-duckdns.token` (archivo privado, **nunca versionado**).
3. Copiar `deploy/duckdns-update.sh` a `/usr/local/bin/duckdns-update.sh` y darle `sudo chmod 755`.
4. Instalar el cron de `deploy/duckdns-cron.txt` con `sudo crontab -e`: actualización cada 5 minutos y respaldo diario a las 03:15.

### 3.3 PostgreSQL y migraciones manuales
1. Crear rol y base con credenciales fuertes generadas para la VM (placeholders `<USUARIO_BD>` y `<CLAVE_BD>`); configurar PostgreSQL para escuchar solo en `localhost`.
2. Aplicar en orden, con `psql -v ON_ERROR_STOP=1`, el esquema y las migraciones manuales:
   - `backend/src/main/resources/schema.sql`
   - `backend/src/main/resources/db/manual/V1__resenas_multifoto.sql` … `V6__resena_edicion.sql` si aplica a una base nueva
   - `backend/src/main/resources/db/manual/V7__resultado_casos.sql`
   - `backend/src/main/resources/db/manual/V8__resena_huellas_bloqueadas.sql`
   - `backend/src/main/resources/db/manual/V9__opciones_media.sql` (`servicio_opciones.video_url`, `opcion_fotos` y limpieza de media general en servicios con opciones activas; ya aplicada y verificada en la BD local, ejecutar en producción antes de arrancar con `SPRING_PROFILES_ACTIVE=prod`)
3. `data.sql` siembra de forma idempotente la fila de `administradoras` (`ON CONFLICT DO NOTHING`). `spring.jpa.hibernate.ddl-auto=validate` valida el esquema al arrancar: **no crea tablas**.

### 3.4 Artefactos, directorios y entorno
1. Generar localmente los artefactos verificados (sin tocar código):
   - `mvn -B test` → 233 pruebas JUnit 5 y `mvn -B -DskipTests package` → `backend/target/mely-faciales.jar`
   - `npm test -- --run` → 52 pruebas Vitest y `npm run build` → `frontend/dist/` (con las 5 imágenes)
2. Crear el usuario dedicado y los directorios:
   - `sudo useradd --system --home-dir /opt/mely-faciales --shell /usr/sbin/nologin mely`
   - `sudo mkdir -p /opt/mely-faciales /var/www/mely-faciales/dist /var/lib/mely-faciales/media/{fotos,videos}`
3. Copiar `mely-faciales.jar` a `/opt/mely-faciales/mely-faciales.jar` y el contenido de `frontend/dist/` a `/var/www/mely-faciales/dist/`, con propietario `mely:mely`.
4. Crear `/etc/mely-faciales.env` a partir de `deploy/env.example`, sustituyendo todos los placeholders:
   - `sudo install -m 600 -o mely -g mely /dev/null /etc/mely-faciales.env`
   - Completar los valores reales y confirmar `sudo chmod 600 /etc/mely-faciales.env`.
   - **`SPRING_PROFILES_ACTIVE=prod` es obligatorio**: `application.properties` declara `spring.profiles.default=local` y `application-local.properties` fija la BD local y `mely.cors.origenes` local; sin el perfil `prod` se activarían esos valores.
   - `MELY_CORS_ORIGENES=https://melyfaciales.duckdns.org` y `MELY_COOKIE_SECURE=true` para la cookie CSRF sobre HTTPS.

### 3.5 systemd y Caddy
1. Copiar `deploy/mely-faciales.service` a `/etc/systemd/system/mely-faciales.service` (usa `EnvironmentFile=/etc/mely-faciales.env`, `Environment=SPRING_PROFILES_ACTIVE=prod`, `User=mely`, `NoNewPrivileges=true`, `ReadWritePaths=/var/lib/mely-faciales/media`).
2. `sudo systemctl daemon-reload`, `sudo systemctl enable --now mely-faciales` y `sudo journalctl -u mely-faciales -f` para comprobar el arranque.
3. Copiar `deploy/Caddyfile` a `/etc/caddy/Caddyfile`:
   - `handle` para `/api/*`, `/acceso*`, `/salir*`, `/panel*` y `/media/*` → `reverse_proxy 127.0.0.1:8080`
   - resto → `root * /var/www/mely-faciales/dist`, `try_files {path} /index.html`, `file_server` (SPA fallback)
   - cabeceras de seguridad y Let's Encrypt automático; todo en un solo origen (sin CORS cruzado)
4. `sudo caddy validate --config /etc/caddy/Caddyfile` y `sudo systemctl reload caddy`; comprobar redirección HTTP→HTTPS y certificado emitido.

### 3.6 Backups y restauración
1. Copiar `deploy/backup.sh` a `/usr/local/bin/backup-mely.sh` con `sudo chmod 755`; lee `/etc/mely-faciales.env` sin imprimir claves, ejecuta `pg_dump -Fc` y copia `$MELY_MEDIA_DIR` con timestamp en `/var/backups/mely-faciales`, con retención de **14 días**.
2. El cron de `deploy/duckdns-cron.txt` lo ejecuta cada día a las 03:15.
3. Restauración: `pg_restore -Fc --clean --if-exists -d <NOMBRE_BD> <dump>` antes de arrancar el servicio y restaurar la copia de `media-<timestamp>` sobre `/var/lib/mely-faciales/media`.

### 3.7 SEO y visibilidad tras tener el origen HTTPS real
1. Sustituir `og:image` en `frontend/index.html` por la URL absoluta `https://melyfaciales.duckdns.org/og-image.png` y añadir `<link rel="canonical" href="https://melyfaciales.duckdns.org/">`.
2. Añadir `frontend/public/sitemap.xml` con ese mismo origen y reconstruir `frontend/dist/` para copiarlo al servidor.
3. Dar de alta `https://melyfaciales.duckdns.org` en Google Search Console y actualizar el perfil de Google Business Profile con el enlace público.
4. Queda diferido para el INC-05 restante: metadatos Open Graph y `keywords` **por servicio** (los globales ya existen en `index.html`).

### 3.8 Smoke controlado y limpieza
Con la aplicación publicada, verificar sin exponer credenciales ni dejar datos de prueba:
- `GET /api/csrf` y envío de `X-XSRF-TOKEN` en POST/PUT/DELETE; login en `/acceso` con la clave real sin superar `MELY_AUTH_INTENTOS`; acceso a `/panel` y cierre en `/salir` (INC-03: 403 cosmético conocido).
- Footer exacto `<a href="/acceso" className="footer-acceso">Mely Faciales</a>`, carga de `/media/**`, SPA fallback en `/servicios`, `/resultados`, `/resenas` y `spring.servlet.multipart.max-file-size=20MB` / `max-request-size=100MB` alineados con `MAX_VIDEO=20 MB` (413 por encima de 20 MB).
- Media por opción: 1 video o hasta 3 fotos por opción (sin media general en servicios con opciones); servicio común con video o hasta 10 fotos intacto; limpieza de archivos tras bajas y reemplazos con `afterCommit`.
- **INC-02/04/06/07:** prueba controlada de validación de reseñas y antiabuso, roles/CSRF/redirecciones, bajas duplicadas y edición/baja concurrente (`404`/`409`, sin `500` ni archivos huérfanos), usando un marcador QA inconfundible (por ejemplo `QA-SMOKE-<fecha>`).
- **Limpieza total:** eliminar reseñas, servicios y casos de prueba, los archivos asociados en `/var/lib/mely-faciales/media` y las huellas/IPs bloqueadas generadas; confirmar el estado limpio frente al snapshot previo. **Nunca** incluir claves, tokens ni datos QA en commits.

### 3.9 Rollback
1. Conservar cada despliegue en `/opt/mely-faciales/releases/` y mantener a mano el último dump y su copia de medios.
2. Ante un fallo: `sudo systemctl stop mely-faciales`, restaurar el JAR anterior, ejecutar `pg_restore` del último respaldo y restaurar `media-<timestamp>`, luego `sudo systemctl start mely-faciales`.
3. Si el problema está en Caddy o DNS: recuperar el `Caddyfile` anterior, `sudo caddy validate` y `sudo systemctl reload caddy`; para DuckDNS, actualizar el token privado y el subdominio.
