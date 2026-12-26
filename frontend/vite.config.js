import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// 기본 빌드는 Spring Boot가 바로 제공하도록 static 폴더에 넣는다.
// demo 모드는 서버 없이 브라우저 안에서만 도는 체험판이다.
export default defineConfig(({ mode }) => ({
  base: './',
  plugins: [react()],
  build: {
    outDir: mode === 'demo' ? 'dist-demo' : '../src/main/resources/static',
    emptyOutDir: true,
  },
  server: {
    proxy: mode === 'demo' ? undefined : { '/api': 'http://localhost:8080' },
  },
}));
