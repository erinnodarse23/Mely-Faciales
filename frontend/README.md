# Mely Faciales · Frontend

Vite + React + TypeScript para la SPA de Mely Faciales: Inicio (con «Sobre mí» fijo), Servicios y Reseñas.

## Desarrollo

Con el backend arrancado en `http://localhost:8080`:

```bash
npm install
npm run dev
```

Vite sirve en `http://localhost:5173` y redirige `/api`, `/acceso`, `/salir` y `/media` al backend (sin CORS). Las rutas son `/` (inicio), `/servicios` (tarjetas de servicio con `incluye`, opciones embebidas, precio opcional, video **o** hasta 10 fotos, selector de medio en el formulario admin) y `/resenas` (muro, formulario con 0..3 fotos y edición segura por 5 minutos mediante token).

El acceso de administradoras es discreto: `/acceso`, con footer `<a href="/acceso" className="footer-acceso">Mely Faciales</a>`. El panel usa el mismo origen y el redirect posterior es relativo, saneado mediante `volver` o `Referer`. El admin gestiona servicios y elimina reseñas; no publica ni edita reseñas.

## Comandos

- `npm run dev`: servidor de desarrollo.
- `npm run build`: comprobación TypeScript y bundle en `dist/`; `public/tratamientos.png` se copia a `dist/tratamientos.png`.
- `npm run preview`: servir el bundle ya generado.
- `npm test`: 36 pruebas Vitest + React Testing Library en verde.

Las peticiones POST/PUT/DELETE envían `X-XSRF-TOKEN` leído de la cookie CSRF del backend.

## Configuración

Copia `.env.example` a `.env` si quieres cambiar el número de WhatsApp o el enlace de Instagram. El número es configurable mediante `MELY_WHATSAPP_NUMERO` y los componentes usan `src/config.ts`; no hay números literales versionados fuera de la configuración permitida.
