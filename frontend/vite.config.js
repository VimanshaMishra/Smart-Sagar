import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import { env } from 'node:process';

const target = env.SAGAR_API || 'http://localhost:8080';
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': target,
      '/live': { target, ws: true },
    },
  },
});
