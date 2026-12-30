# Mely Faciales · Frontend

Vite + React + TypeScript para la SPA de Mely Faciales: menú cerrado `Inicio | Servicios | Resultados | Reseñas` (Inicio con «Sobre mí» fijo).

## Desarrollo

Con el backend arrancado en `http://localhost:8080`:

```bash
npm install
npm run dev
```

Vite sirve en `http://localhost:5173` y redirige `/api`, `/acceso`, `/salir` y `/media` al backend (sin CORS). Las rutas son `/` (inicio), `/servicios` (tarjetas de servicio con `incluye` **o** `opciones[]`, precio opcional, servicio común con video **o** hasta 10 fotos y servicio con opciones con media solo por opción —1 video **o** hasta 3 fotos, excluyentes—, selector de medio general o por opción en el formulario admin), `/resultados` (evoluciones con «Antes» y sesiones ordenadas, CRUD admin con hasta 10 sesiones y eliminación definitiva) y `/resenas` (muro, formulario con 0..3 fotos y edición segura por 5 minutos mediante token).

El acceso de administradoras es discreto: `/acceso`, con footer `<a href="/acceso" className="footer-acceso">Mely Faciales</a>`. El panel usa el mismo origen y el redirect posterior es relativo, saneado mediante `volver` o `Referer`. El admin gestiona servicios y resultados y elimina reseñas; no publica ni edita reseñas. La acción «Eliminar» de servicios y resultados pide confirmación de borrado definitivo y llama a `DELETE` (borrado físico en backend, incluidas las fotos y, en servicios, las reseñas con bloqueo persistente de sus huellas antiabuso).

## Comandos

- `npm run dev`: servidor de desarrollo.
- `npm run build`: comprobación TypeScript y bundle en `dist/` (incluye los assets públicos restantes).
- `npm run preview`: servir el bundle ya generado.
- `npm test`: 54 pruebas Vitest + React Testing Library en verde.

Las peticiones POST/PUT/DELETE envían `X-XSRF-TOKEN` leído de la cookie CSRF del backend.

## Configuración

Copia `.env.example` a `.env` si quieres cambiar el número de WhatsApp o el enlace de Instagram. El número es configurable mediante `MELY_WHATSAPP_NUMERO` y los componentes usan `src/config.ts`; no hay números literales versionados fuera de la configuración permitida.
