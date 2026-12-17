# Mely Faciales · Frontend

Vite + React + TypeScript para la SPA pública de Mely Faciales (Construcción 6): Inicio/Sobre mí, Servicios y Reseñas.

## Desarrollo

Con el backend arrancado en `http://localhost:8080`:

```bash
npm install
npm run dev
```

Vite sirve en `http://localhost:5173` y redirige `/api`, `/acceso`, `/salir` y `/media` al backend (sin CORS). Las rutas son `/` (inicio con Sobre mí), `/servicios` (tarjetas de servicio con video, incluye, opciones y precio opcional, más detalle) y `/resenas` (muro y formulario tras el botón «Agregar reseña»).

## Comandos

- `npm run dev`: servidor de desarrollo.
- `npm run build`: comprobación TypeScript y bundle en `dist/`.
- `npm run preview`: servir el bundle ya generado.
- `npm test`: pruebas Vitest + React Testing Library.

## Configuración

Copia `.env.example` a `.env` si quieres cambiar el número de WhatsApp o el enlace de Instagram. El número real vive solo en esa configuración; los componentes usan `src/config.ts`.
