'use client';

import { ChangeEvent, useEffect, useState } from 'react';
import { apiFetch, clearSession, getSession, Session } from '../lib/auth';

type QueueSort = 'timeWaiting' | 'orderValue' | 'category' | 'keywords';
interface SellerHealth { sellerId: number; sellerName: string; orderCount: number; openPriorityQuestions: number; health: string; }
interface OpsQuestion { questionId: number; orderId: number; sellerName: string; body: string; priority: string; orderValue: number; }
const label = (value: string): string => value.replace('_', ' ').toLowerCase().replace(/\b\w/g, (letter) => letter.toUpperCase());

export default function OpsDashboard() {
  const [session, setSession] = useState<Session | null>(null);
  const [health, setHealth] = useState<SellerHealth[]>([]);
  const [questions, setQuestions] = useState<OpsQuestion[]>([]);
  const [sort, setSort] = useState<QueueSort>('timeWaiting');
  const [error, setError] = useState('');

  useEffect(() => {
    const current = getSession();
    if (!current || current.role !== 'OPS_LEADERSHIP') { window.location.replace('/'); return; }
    setSession(current); void load(current, 'timeWaiting');
  }, []);

  async function load(currentSession: Session, selectedSort: QueueSort) {
    try {
      const [healthResponse, questionResponse] = await Promise.all([apiFetch('/api/ops/sellers/health', currentSession), apiFetch(`/api/ops/open-questions?sort=${selectedSort}`, currentSession)]);
      if (!healthResponse.ok || !questionResponse.ok) throw new Error('Could not load Ops data.');
      setHealth(await healthResponse.json() as SellerHealth[]);
      setQuestions(await questionResponse.json() as OpsQuestion[]);
    } catch (loadError) { setError(loadError instanceof Error ? loadError.message : 'Could not load Ops data.'); }
  }

  function changeSort(event: ChangeEvent<HTMLSelectElement>) {
    const value = event.target.value as QueueSort;
    setSort(value);
    if (session) void load(session, value);
  }

  if (!session) return null;
  return <main><header className="hero"><div><p className="eyebrow">Ops Leadership · {session.username}</p><h1>Store health overview</h1><p className="subtitle">See seller risk signals and the conversations that need attention.</p></div><button className="secondary" onClick={() => { clearSession(); window.location.assign('/'); }}>Sign out</button></header>{error && <p className="error">{error}</p>}<section className="metrics">{health.map((seller) => <article className="metric" key={seller.sellerId}><span>{seller.sellerName} · {label(seller.health)}</span><strong>{seller.orderCount}</strong><small>{seller.openPriorityQuestions} open priority questions</small></article>)}</section><section className="panel"><div className="panel-heading"><div><p className="eyebrow">Cross-store queue</p><h2>Open buyer questions</h2></div><label className="state-control">Sort by<select value={sort} onChange={changeSort}><option value="timeWaiting">Time waiting</option><option value="orderValue">Order value</option><option value="category">Product category</option><option value="keywords">Priority keywords</option></select></label></div><div className="questions">{questions.map((question) => <article className="question" key={question.questionId}><div className="question-main"><div className="question-meta"><span>{question.sellerName}</span><span>Order #{question.orderId}</span><span className={`badge priority-${question.priority.toLowerCase()}`}>{label(question.priority)}</span></div><p>{question.body}</p></div><strong>${question.orderValue}</strong></article>)}{questions.length === 0 && <p className="empty">No open questions.</p>}</div></section></main>;
}