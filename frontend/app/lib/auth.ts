'use client';

const SESSION_KEY = 'seller-command-session';

export type Role = 'SELLER' | 'OPS_LEADERSHIP';

export interface Session {
  accessToken: string;
  userId: number;
  username: string;
  role: Role;
}

interface TokenClaims {
  userId: number;
  sub: string;
  role: Role;
}

export function backendUrl(path: string): string {
  const host = window.location.host.replace('3000', '8080');
  return `${window.location.protocol}//${host}${path}`;
}

export function decodeToken(token: string): TokenClaims {
  const segment = token.split('.')[1];
  if (!segment) throw new Error('Invalid access token.');
  const payload = segment.replace(/-/g, '+').replace(/_/g, '/');
  return JSON.parse(window.atob(payload)) as TokenClaims;
}

export function saveSession(accessToken: string): Session {
  const claims = decodeToken(accessToken);
  const session: Session = { accessToken, userId: claims.userId, username: claims.sub, role: claims.role };
  window.localStorage.setItem(SESSION_KEY, JSON.stringify(session));
  return session;
}

export function getSession(): Session | null {
  const value = window.localStorage.getItem(SESSION_KEY);
  if (!value) return null;
  try {
    const session = JSON.parse(value) as Partial<Session>;
    if (!session.accessToken || !session.role || !session.username || !session.userId) throw new Error('Invalid session');
    return session as Session;
  } catch {
    window.localStorage.removeItem(SESSION_KEY);
    return null;
  }
}

export function clearSession(): void {
  window.localStorage.removeItem(SESSION_KEY);
}

export async function apiFetch(path: string, session: Session, options: RequestInit = {}): Promise<Response> {
  const headers = { ...(options.headers ?? {}), Authorization: `Bearer ${session.accessToken}` };
  return fetch(backendUrl(path), { ...options, headers });
}