'use client';

const SESSION_KEY = 'seller-command-session';

export function backendUrl(path) {
  const host = window.location.host.replace('3000', '8080');
  return `${window.location.protocol}//${host}${path}`;
}

export function decodeToken(token) {
  const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
  return JSON.parse(window.atob(payload));
}

export function saveSession(accessToken) {
  const claims = decodeToken(accessToken);
  const session = { accessToken, userId: claims.userId, username: claims.sub, role: claims.role };
  window.localStorage.setItem(SESSION_KEY, JSON.stringify(session));
  return session;
}

export function getSession() {
  const value = window.localStorage.getItem(SESSION_KEY);
  if (!value) return null;
  try {
    const session = JSON.parse(value);
    if (!session.accessToken || !session.role) throw new Error('Invalid session');
    return session;
  } catch { window.localStorage.removeItem(SESSION_KEY); return null; }
}

export function clearSession() { window.localStorage.removeItem(SESSION_KEY); }

export async function apiFetch(path, session, options = {}) {
  const headers = { ...(options.headers || {}), Authorization: `Bearer ${session.accessToken}` };
  return fetch(backendUrl(path), { ...options, headers });
}
