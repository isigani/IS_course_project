import { defineConfig, loadEnv } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '');
  const core = env.CORE_URL || 'http://localhost:19080';
  const payment = env.PAYMENT_URL || 'http://localhost:19081';
  const rating = env.RATING_URL || 'http://localhost:19082';
  const notify = env.NOTIFY_URL || 'http://localhost:19083';

  return {
    plugins: [react()],
    server: {
      port: 5173,
      proxy: {
        '/api/payments': payment,
        '/api/rating': rating,
        '/api/reviews': rating,
        '/api/rating-events': rating,
        '/api/cabinet': notify,
        '/api/notifications': notify,
        '/api': core,
      },
    },
  };
});
