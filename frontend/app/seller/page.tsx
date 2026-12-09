'use client';

import { ChangeEvent, useEffect, useMemo, useState } from 'react';
import { Bar, BarChart, Cell, Legend, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { apiFetch, clearSession, getSession, Session } from '../lib/auth';
import { sellerCoaching } from './coaching';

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

interface ProductMetric {
  productId: number;
  name: string;
  category: string;
  currentStock: number;
}

interface ResponseTime { averageResponseHours: number; }
interface RevenueTrend { revenueLastWeek: number; }
interface UnresolvedQuestions { unresolvedQuestionBacklog: number; }

const label = (value: string): string => value.replace('_', ' ').toLowerCase().replace(/\b\w/g, (letter) => letter.toUpperCase());
const statusColors = ['#315efb', '#0e9f6e', '#c77c00', '#8b5cf6'];

export default function SellerDashboard() {
  const [session, setSession] = useState<Session | null>(null);
  const [questions, setQuestions] = useState<SellerQuestion[]>([]);
  const [ordersPerStatus, setOrdersPerStatus] = useState<Record<string, number>>({});
  const [topProducts, setTopProducts] = useState<ProductMetric[]>([]);
  const [averageResponseHours, setAverageResponseHours] = useState(0);
  const [revenueLastWeek, setRevenueLastWeek] = useState(0);
  const [unresolvedBacklog, setUnresolvedBacklog] = useState(0);
  const [error, setError] = useState('');

  useEffect(() => {
    const current = getSession();
    if (!current || current.role !== 'SELLER') { window.location.replace('/'); return; }
    setSession(current);
    void loadDashboard(current);
  }, []);

  const counts = useMemo(() => states.map((state) => ({ state, count: questions.filter((question) => question.state === state).length })), [questions]);

  async function loadDashboard(current: Session) {
    try {
      const responses = await Promise.all([
        apiFetch(`/api/bff/sellers/${current.userId}/questions`, current),
        apiFetch('/api/seller/metrics/orders-per-status', current),
        apiFetch('/api/seller/metrics/top-selling-products', current),
        apiFetch('/api/seller/metrics/average-response-time', current),
        apiFetch('/api/seller/metrics/revenue-trend', current),
        apiFetch('/api/seller/metrics/unresolved-questions', current)
      ]);
      if (responses.some((response) => !response.ok)) throw new Error('Could not load the seller dashboard.');
      const [questionData, statusData, productData, responseTimeData, revenueData, unresolvedData] = await Promise.all([
        responses[0].json() as Promise<SellerQuestion[]>,
        responses[1].json() as Promise<Record<string, number>>,
        responses[2].json() as Promise<ProductMetric[]>,
        responses[3].json() as Promise<ResponseTime>,
        responses[4].json() as Promise<RevenueTrend>,
        responses[5].json() as Promise<UnresolvedQuestions>
      ]);
      setQuestions(questionData);
      setOrdersPerStatus(statusData);
      setTopProducts(productData);
      setAverageResponseHours(responseTimeData.averageResponseHours);
      setRevenueLastWeek(revenueData.revenueLastWeek);
      setUnresolvedBacklog(unresolvedData.unresolvedQuestionBacklog);
    } catch (loadError: unknown) { setError(loadError instanceof Error ? loadError.message : 'Could not load the seller dashboard.'); }
  }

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
  const statusData = Object.entries(ordersPerStatus).map(([status, value]) => ({ name: label(status), value }));
  const salesCount = statusData.reduce((total, status) => total + status.value, 0);
  const coaching = sellerCoaching(unresolvedBacklog, salesCount, revenueLastWeek);
  return <main><header className="hero"><div><p className="eyebrow">Seller workspace · {session.username}</p><h1>Sales and question command center</h1><p className="subtitle">Track sales performance while keeping every buyer conversation moving.</p></div><button className="secondary" onClick={logout}>Sign out</button></header>{error && <p className="error">{error}</p>}{coaching && <aside className="coaching" aria-live="polite"><span>Growth suggestion</span><p>{coaching}</p></aside>}<section className="metrics seller-summary"><article className="metric"><span>Revenue this week</span><strong>${Number(revenueLastWeek).toFixed(2)}</strong><small>From seller revenue trend</small></article><article className="metric"><span>Average response time</span><strong>{averageResponseHours.toFixed(1)}h</strong><small>For resolved buyer questions</small></article><article className="metric"><span>Unresolved questions</span><strong>{unresolvedBacklog}</strong><small>Current service backlog</small></article></section><section className="chart-grid"><article className="panel chart-panel"><div className="panel-heading"><div><p className="eyebrow">Order progress</p><h2>Orders per status</h2></div></div><div className="chart"><ResponsiveContainer width="100%" height={270}><PieChart><Pie data={statusData} dataKey="value" nameKey="name" innerRadius={58} outerRadius={95} paddingAngle={4}>{statusData.map((entry, index) => <Cell key={entry.name} fill={statusColors[index % statusColors.length]} />)}</Pie><Tooltip /><Legend /></PieChart></ResponsiveContainer></div></article><article className="panel chart-panel"><div className="panel-heading"><div><p className="eyebrow">Catalog signal</p><h2>Top-selling products</h2></div></div><div className="chart"><ResponsiveContainer width="100%" height={270}><BarChart data={topProducts} layout="vertical" margin={{ top: 6, right: 18, left: 15, bottom: 0 }}><XAxis type="number" allowDecimals={false} tickLine={false} axisLine={false} /><YAxis type="category" dataKey="name" width={105} tickLine={false} axisLine={false} /><Tooltip formatter={(value) => [value, 'Current stock']} /><Bar dataKey="currentStock" name="Current stock" fill="#315efb" radius={[0, 5, 5, 0]} /></BarChart></ResponsiveContainer></div></article></section><section className="metrics"><article className="metric"><span>Open</span><strong>{counts.find((item) => item.state === 'OPEN')?.count ?? 0}</strong><small>Awaiting action</small></article><article className="metric"><span>Resolved</span><strong>{counts.find((item) => item.state === 'RESOLVED')?.count ?? 0}</strong><small>Completed conversations</small></article><article className="metric"><span>Blocked</span><strong>{counts.find((item) => item.state === 'BLOCKED')?.count ?? 0}</strong><small>Needs follow-up</small></article></section><section className="panel"><div className="panel-heading"><div><p className="eyebrow">Seller-owned queue</p><h2>Buyer questions</h2></div><span>{questions.length} total</span></div><div className="questions">{questions.map((question) => <article className="question" key={question.id}><div className="question-main"><div className="question-meta"><span>Order #{question.orderId}</span><span className={`badge ${question.state.toLowerCase()}`}>{label(question.state)}</span><span className={`badge priority-${question.priority.toLowerCase()}`}>{label(question.priority)}</span></div><p>{question.body}</p></div><label className="state-control">Update status<select value={question.state} onChange={(event: ChangeEvent<HTMLSelectElement>) => updateState(question.id, event.target.value as QuestionState)}>{states.map((state) => <option key={state}>{state}</option>)}</select></label></article>)}{questions.length === 0 && <p className="empty">No questions assigned to this seller.</p>}</div></section></main>;
}