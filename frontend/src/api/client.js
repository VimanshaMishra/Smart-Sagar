import axios from 'axios';

export const api = axios.create({ timeout: 16000 });
let session = null;
let refreshing;
const listeners = new Set();
export const currentUser = () => session;
export const subscribe = fn => { listeners.add(fn); return () => listeners.delete(fn); };

function save(value) {
  session = value;
  listeners.forEach(fn => fn());
}

export async function authenticate(mode, credentials) {
  const response = await api.post('/api/auth/' + mode, credentials);
  save(response.data);
}

export async function logout() {
  const previous = session;
  save(null);
  if (previous) await api.post('/api/auth/logout', { refreshToken: previous.refreshToken });
}

api.interceptors.request.use(config => {
  if (session && !config.url.startsWith('/api/auth/')) {
    config.headers.Authorization = 'Bearer ' + session.accessToken;
  }
  return config;
});

api.interceptors.response.use(null, async err => {
  const config = err.config;
  if (!session || err.response?.status !== 401 || config.retried || !config.headers.Authorization) throw err;
  const before = session;
  if (config.headers.Authorization === 'Bearer ' + before.accessToken) {
    refreshing ??= api.post('/api/auth/refresh', { refreshToken: before.refreshToken })
      .then(({ data }) => { if (session === before) save(data); })
      .catch(error => { if (session === before) save(null); throw error; })
      .finally(() => { refreshing = null; });
    await refreshing;
  }
  if (session?.email !== before.email) throw err;
  config.retried = true;
  return api(config);
});

export function explain(err) {
  const data = err.response?.data;
  if (data?.errors) {
    const fields = Object.entries(data.errors).map(([key, reason]) => key + ' ' + reason);
    if (fields.length) return fields.join(', ');
  }
  return data?.message || 'Request failed. Please try again.';
}
