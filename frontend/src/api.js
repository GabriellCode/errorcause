const API_BASE = import.meta.env.VITE_API_URL || '/api';

const TOKEN_KEY = 'errorcause_jwt_token';
const USER_KEY = 'errorcause_user';

export function getStoredToken() {
  return localStorage.getItem(TOKEN_KEY);
}

export function getStoredUser() {
  try {
    const raw = localStorage.getItem(USER_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export function saveSession(authResponse) {
  localStorage.setItem(TOKEN_KEY, authResponse.token);
  localStorage.setItem(USER_KEY, JSON.stringify(authResponse.user));
}

export function clearSession() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
}

async function request(path, options = {}) {
  const token = getStoredToken();
  const headers = {
    'Content-Type': 'application/json',
    'X-Client-Type': 'WEB',
    ...(options.headers || {}),
  };

  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  const res = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
  });

  if (res.status === 204) {
    return null;
  }

  const contentType = res.headers.get('content-type') || '';
  const data = contentType.includes('application/json')
    ? await res.json()
    : { error: await res.text() };

  if (!res.ok) {
    if (res.status === 401 && token && !path.startsWith('/auth/login')) {
      clearSession();
    }
    const err = new Error(data?.error || `Erro na requisição (HTTP ${res.status})`);
    err.status = res.status;
    throw err;
  }

  return data;
}

export const api = {
  health: () => request('/health'),

  register: (payload) =>
    request('/auth/register', {
      method: 'POST',
      body: JSON.stringify({ ...payload, clientType: 'WEB' }),
    }),

  login: (payload) =>
    request('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ ...payload, clientType: 'WEB' }),
    }),

  me: () => request('/auth/me'),
  sessions: () => request('/auth/sessions'),
  logout: () => request('/auth/logout', { method: 'POST' }),
  logoutAll: () => request('/auth/logout-all', { method: 'POST' }),

  analyzeError: (payload) =>
    request('/errors/analyze', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  getHistory: () => request('/errors/history'),
  deleteHistoryItem: (id) => request(`/errors/history/${id}`, { method: 'DELETE' }),

  getKnowledgeBase: () => request('/knowledge-base'),
  createKnowledgeEntry: (payload) =>
    request('/knowledge-base', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  deleteKnowledgeEntry: (id) => request(`/knowledge-base/${id}`, { method: 'DELETE' }),

  getSettings: () => request('/settings'),
  updateSettings: (payload) =>
    request('/settings', {
      method: 'PUT',
      body: JSON.stringify(payload),
    }),
};
