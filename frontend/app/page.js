'use client';

import { useEffect, useState } from 'react';
import { backendUrl, getSession, saveSession } from './lib/auth';

export default function LoginPage() {
  const [username, setUsername] = useState('Seller1');
  const [password, setPassword] = useState('Colombia123');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const session = getSession();
    if (session) window.location.replace(session.role === 'SELLER' ? '/seller' : '/ops');
  }, []);

  async function submit(event) {
    event.preventDefault();
    setError('');
    setLoading(true);
    try {
      const response = await fetch(backendUrl('/api/auth/token'), {
        method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username, password })
      });
      if (!response.ok) throw new Error('Invalid username or password.');
      const { accessToken } = await response.json();
      const session = saveSession(accessToken);
      window.location.assign(session.role === 'SELLER' ? '/seller' : '/ops');
    } catch (loginError) {
      setError(loginError.message);
      setLoading(false);
    }
  }

  return (
    <main className="login-shell">
      <section className="login-card">
        <p className="eyebrow">Commerce operations</p>
        <h1>Sign in to your workspace.</h1>
        <p className="subtitle">Use your assigned Seller or Ops Leadership account.</p>
        <form onSubmit={submit}>
          <label>
            Username
            <input
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              autoComplete="username"
              required
            />
          </label>
          <label>
            Password
            <input
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              type="password"
              autoComplete="current-password"
              required
            />
          </label>
          {error && <p className="error">{error}</p>}
          <button disabled={loading}>{loading ? 'Signing in…' : 'Sign in'}</button>
        </form>
        <p className="hint">
          Development users: Seller1, Seller2, Seller3, OpsLeadershipAdmin
          <br />
          Password: Colombia123
        </p>
      </section>
    </main>
  );
}
