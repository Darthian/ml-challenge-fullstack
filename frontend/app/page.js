'use client';

import { useEffect, useMemo, useState } from 'react';

const SELLER_ID = 1;
const states = ['OPEN', 'RESOLVED', 'BLOCKED'];

function backendUrl(path) {
  if (typeof window === 'undefined') return path;
  const host = window.location.host.replace('3000', '8080');
  return `${window.location.protocol}//${host}${path}`;
}

function formatState(state) {
  return state.charAt(0) + state.slice(1).toLowerCase();
}

export default function Dashboard() {
  const [questions, setQuestions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [live, setLive] = useState(false);

  useEffect(() => {
    let source;
    async function loadQuestions() {
      try {
        const response = await fetch(backendUrl(`/api/bff/sellers/${SELLER_ID}/questions`));
        if (!response.ok) throw new Error('Could not load seller questions.');
        setQuestions(await response.json());
      } catch (loadError) {
        setError(loadError.message);
      } finally {
        setLoading(false);
      }
    }

    loadQuestions();
    source = new EventSource(backendUrl('/api/bff/question-events'));
    source.onopen = () => setLive(true);
    source.onerror = () => setLive(false);
    source.addEventListener('question-state-changed', (event) => {
      const update = JSON.parse(event.data);
      if (update.sellerId !== SELLER_ID) return;
      setQuestions((current) => current.map((question) =>
        question.id === update.questionId ? { ...question, state: update.state } : question));
    });
    return () => source?.close();
  }, []);

  const counts = useMemo(() => states.map((state) => ({
    state,
    count: questions.filter((question) => question.state === state).length
  })), [questions]);

  async function updateState(questionId, state) {
    setError('');
    try {
      const response = await fetch(backendUrl(`/api/questions/${questionId}/state`), {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ state })
      });
      if (!response.ok) throw new Error('Could not update the question.');
      const updated = await response.json();
      setQuestions((current) => current.map((question) => question.id === updated.id ? updated : question));
    } catch (updateError) {
      setError(updateError.message);
    }
  }

  return (
    <main>
      <section className="hero">
        <div>
          <p className="eyebrow">Seller workspace · Seller #{SELLER_ID}</p>
          <h1>Question command center</h1>
          <p className="subtitle">Prioritize buyer conversations and keep every order moving.</p>
        </div>
        <div className={`live ${live ? 'connected' : ''}`}><span />{live ? 'Live updates connected' : 'Reconnecting to live updates'}</div>
      </section>

      <section className="metrics" aria-label="Question metrics">
        {counts.map(({ state, count }) => <article key={state} className="metric">
          <span>{formatState(state)}</span><strong>{count}</strong>
        </article>)}
      </section>

      <section className="panel">
        <div className="panel-heading"><div><p className="eyebrow">Live queue</p><h2>Buyer questions</h2></div><span>{questions.length} total</span></div>
        {error && <p className="error" role="alert">{error}</p>}
        {loading ? <p className="empty">Loading questions…</p> : questions.length === 0 ? <p className="empty">No questions yet.</p> :
          <div className="questions">{questions.map((question) => <article className="question" key={question.id}>
            <div className="question-main"><div className="question-meta"><span>Order #{question.orderId}</span><span className={`badge ${question.state.toLowerCase()}`}>{formatState(question.state)}</span></div><p>{question.body}</p></div>
            <label className="state-control">Update status<select value={question.state} onChange={(event) => updateState(question.id, event.target.value)} aria-label={`Status for order ${question.orderId}`}>
              {states.map((state) => <option key={state} value={state}>{formatState(state)}</option>)}
            </select></label>
          </article>)}</div>}
      </section>
    </main>
  );
}
