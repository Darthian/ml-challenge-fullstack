'use client';

import { ChangeEvent, useEffect, useMemo, useState } from 'react';
import { apiFetch, clearSession, getSession, Session } from '../lib/auth';

const states = ['OPEN', 'RESOLVED', 'BLOCKED'] as const;
type QuestionState = typeof states[number];
type QuestionPriority = 'NORMAL' | 'HIGH_PRIORITY' | 'CRITICAL';

interface SellerQuestion {
  id: number;
  orderId: number;
  body: string;
  state: QuestionState;
  priority: QuestionPriority;
}

const label = (value: string): string => value.replace('_', ' ').toLowerCase().replace(/\b\w/g, (letter) => letter.toUpperCase());

export default function SellerDashboard() {
  const [session, setSession] = useState<Session | null>(null);
  const [questions, setQuestions] = useState<SellerQuestion[]>([]);
  const [error, setError] = useState('');

  useEffect(() => {
    const current = getSession();
    if (!current || current.role !== 'SELLER') { window.location.replace('/'); return; }
    setSession(current);
    apiFetch(`/api/bff/sellers/${current.userId}/questions`, current)
      .then(async (response) => { if (!response.ok) throw new Error('Could not load questions.'); return response.json() as Promise<SellerQuestion[]>; })
      .then(setQuestions)
      .catch((loadError: unknown) => setError(loadError instanceof Error ? loadError.message : 'Could not load questions.'));
  }, []);

  const counts = useMemo(() => states.map((state) => ({ state, count: questions.filter((question) => question.state === state).length })), [questions]);

  async function updateState(id: number, state: QuestionState) {
    if (!session) return;
    try {
      const response = await apiFetch(`/api/questions/${id}/state`, session, { method: 'PATCH', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ state }) });
      if (!response.ok) throw new Error('Could not update the question.');
      const updated = await response.json() as SellerQuestion;
      setQuestions((items) => items.map((question) => question.id === id ? updated : question));
    } catch (updateError) { setError(updateError instanceof Error ? updateError.message : 'Could not update the question.'); }
  }

  function logout() { clearSession(); window.location.assign('/'); }
  if (!session) return null;
  return <main><header className="hero"><div><p className="eyebrow">Seller workspace · {session.username}</p><h1>Question command center</h1><p className="subtitle">Prioritize buyer conversations and keep every order moving.</p></div><button className="secondary" onClick={logout}>Sign out</button></header><section className="metrics">{counts.map(({ state, count }) => <article key={state} className="metric"><span>{label(state)}</span><strong>{count}</strong></article>)}</section><section className="panel"><div className="panel-heading"><div><p className="eyebrow">Seller-owned queue</p><h2>Buyer questions</h2></div><span>{questions.length} total</span></div>{error && <p className="error">{error}</p>}<div className="questions">{questions.map((question) => <article className="question" key={question.id}><div className="question-main"><div className="question-meta"><span>Order #{question.orderId}</span><span className={`badge ${question.state.toLowerCase()}`}>{label(question.state)}</span><span className={`badge priority-${question.priority.toLowerCase()}`}>{label(question.priority)}</span></div><p>{question.body}</p></div><label className="state-control">Update status<select value={question.state} onChange={(event: ChangeEvent<HTMLSelectElement>) => updateState(question.id, event.target.value as QuestionState)}>{states.map((state) => <option key={state}>{state}</option>)}</select></label></article>)}</div></section></main>;
}