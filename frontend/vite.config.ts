import fs from 'node:fs';
import path from 'node:path';
import { defineConfig, loadEnv } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '');
  const apiProxyTarget = env.VITE_API_PROXY_TARGET || 'http://127.0.0.1:8080';
  const localPfxPath = path.resolve(process.cwd(), '.certs/localhost.pfx');
  const localHttps = fs.existsSync(localPfxPath)
    ? { pfx: fs.readFileSync(localPfxPath), passphrase: 'local-dev-only' }
    : undefined;

  return {
    plugins: [react()],
    server: {
      port: 5174,
      strictPort: true,
      ...(localHttps ? { https: localHttps } : {}),
      headers: {
        'Cross-Origin-Opener-Policy': 'same-origin-allow-popups',
      },
      proxy: {
        '/api': {
          target: apiProxyTarget,
          changeOrigin: true,
        },
      },
    },
  };
});
