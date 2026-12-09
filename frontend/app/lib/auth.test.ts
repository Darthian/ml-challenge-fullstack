import { afterEach, describe, expect, it, vi } from 'vitest';
import { apiFetch, backendUrl, clearSession, decodeToken, getSession, saveSession } from './auth';

const sessionKey = 'seller-command-session';

function tokenFor(claims: object): string {
  return `header.${window.btoa(JSON.stringify(claims))}.signature`;
}

afterEach(() => {
  window.localStorage.clear();
  vi.restoreAllMocks();
});

describe('browser authentication helpers', () => {
  it('builds the backend URL from the current frontend host', () => {
    expect(backendUrl('/api/auth/token')).toBe('http://localhost:8080/api/auth/token');
  });

  it('decodes JWT claims', () => {
    expect(decodeToken(tokenFor({ userId: 1, sub: 'Seller1', role: 'SELLER' }))).toEqual({
      userId: 1,
      sub: 'Seller1',
      role: 'SELLER'
    });
  });

  it('rejects tokens without a payload', () => {
    expect(() => decodeToken('invalid-token')).toThrow('Invalid access token.');
  });

  it('persists and clears the decoded session', () => {
    const accessToken = tokenFor({ userId: 4, sub: 'OpsLeadershipAdmin', role: 'OPS_LEADERSHIP' });
    expect(saveSession(accessToken)).toEqual({ accessToken, userId: 4, username: 'OpsLeadershipAdmin', role: 'OPS_LEADERSHIP' });
    expect(getSession()?.username).toBe('OpsLeadershipAdmin');
    clearSession();
    expect(getSession()).toBeNull();
  });

  it('removes malformed persisted session data', () => {
    window.localStorage.setItem(sessionKey, '{not-json');
    expect(getSession()).toBeNull();
    expect(window.localStorage.getItem(sessionKey)).toBeNull();
  });

  it('adds the bearer token to authenticated API requests', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response(null, { status: 200 }));
    const session = { accessToken: 'token-123', userId: 1, username: 'Seller1', role: 'SELLER' as const };

    await apiFetch('/api/seller/orders', session, { headers: { Accept: 'application/json' } });

    expect(fetchMock).toHaveBeenCalledWith('http://localhost:8080/api/seller/orders', {
      headers: { Accept: 'application/json', Authorization: 'Bearer token-123' }
    });
  });
});