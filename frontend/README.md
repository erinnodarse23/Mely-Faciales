# Mely Faciales · Frontend

Vite + React + TypeScript para la UI pública de Mely Faciales (Construcción 6, MVP).

## Desarrollo

Con el backend arrancado en `http://localhost:8080`:

```bash
npm install
npm run dev
```

Vite sirve en `http://localhost:5173` y redirige `/api`, `/acceso`, `/salir` y `/media` al backend (sin CORS).

## Comandos

- `npm run dev`: servidor de desarrollo.
- `npm run build`: comprobación TypeScript y bundle en `dist/`.
- `npm run preview`: servir el bundle ya generado.
- `npm test`: pruebas Vitest + React Testing Library.

## Configuración

Copia `.env.example` a `.env` si quieres cambiar el número de WhatsApp o el enlace de Instagram. El número real vive solo en esa configuración; los componentes usan `src/config.ts`.
