import { defineConfig } from 'vitest/config';

const backend = 'http://localhost:8080';

export default defineConfig({
  server: {
    port: 5173,
    proxy: {
      '/api': backend,
      '/acceso': backend,
      '/salir': backend,
      '/media': backend,
    },
  },
  test: {
    environment: 'jsdom',
    setupFiles: './src/test/setup.ts',
    css: true,
  },
});
