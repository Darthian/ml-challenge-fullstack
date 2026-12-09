'use client';

import { useEffect, useMemo, useState } from 'react';
import { apiFetch, clearSession, getSession } from '../lib/auth';
const states = ['OPEN', 'RESOLVED', 'BLOCKED'];
const label = (value) => value.replace('_', ' ').toLowerCase().replace(/\b\w/g, (letter) => letter.toUpperCase());

export default function SellerDashboard() {
  const [session, setSession] = useState(null); const [questions, setQuestions] = useState([]); const [error, setError] = useState('');
  useEffect(() => { const current = getSession(); if (!current || current.role !== 'SELLER') { window.location.replace('/'); return; } setSession(current); apiFetch(`/api/bff/sellers/${current.userId}/questions`, current).then(async (r) => { if (!r.ok) throw new Error('Could not load questions.'); return r.json(); }).then(setQuestions).catch((e) => setError(e.message)); }, []);
  const counts = useMemo(() => states.map((state) => ({ state, count: questions.filter((q) => q.state === state).length })), [questions]);
  async function updateState(id, state) { try { const response = await apiFetch(`/api/questions/${id}/state`, session, { method: 'PATCH', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ state }) }); if (!response.ok) throw new Error('Could not update the question.'); const updated = await response.json(); setQuestions((items) => items.map((q) => q.id === id ? updated : q)); } catch (e) { setError(e.message); } }
  function logout() { clearSession(); window.location.assign('/'); }
  if (!session) return null;
  return <main><header className="hero"><div><p className="eyebrow">Seller workspace · {session.username}</p><h1>Question command center</h1><p className="subtitle">Prioritize buyer conversations and keep every order moving.</p></div><button className="secondary" onClick={logout}>Sign out</button></header><section className="metrics">{counts.map(({ state, count }) => <article key={state} className="metric"><span>{label(state)}</span><strong>{count}</strong></article>)}</section><section className="panel"><div className="panel-heading"><div><p className="eyebrow">Seller-owned queue</p><h2>Buyer questions</h2></div><span>{questions.length} total</span></div>{error && <p className="error">{error}</p>}<div className="questions">{questions.map((q) => <article className="question" key={q.id}><div className="question-main"><div className="question-meta"><span>Order #{q.orderId}</span><span className={`badge ${q.state.toLowerCase()}`}>{label(q.state)}</span><span className={`badge priority-${q.priority.toLowerCase()}`}>{label(q.priority)}</span></div><p>{q.body}</p></div><label className="state-control">Update status<select value={q.state} onChange={(e) => updateState(q.id, e.target.value)}>{states.map((state) => <option key={state}>{state}</option>)}</select></label></article>)}</div></section></main>;
}
