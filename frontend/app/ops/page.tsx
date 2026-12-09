'use client';

import { ChangeEvent, useEffect, useState } from 'react';
import { Cell, Legend, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis, Bar, BarChart } from 'recharts';
import { apiFetch, clearSession, getSession, Session } from '../lib/auth';

type QueueSort = 'timeWaiting' | 'orderValue' | 'category' | 'keywords';
interface SellerHealth { sellerId: number; sellerName: string; orderCount: number; openPriorityQuestions: number; health: string; }
interface OpsQuestion { questionId: number; orderId: number; sellerName: string; body: string; priority: string; orderValue: number; waitingSince: string; }
const label = (value: string): string => value.replace('_', ' ').toLowerCase().replace(/\b\w/g, (letter) => letter.toUpperCase());
const healthColor: Record<string, string> = { HEALTHY: '#0e9f6e', ATTENTION: '#c77c00', LOW: '#dc3c4d' };
const priorityColor: Record<string, string> = { NORMAL: '#64708b', HIGH_PRIORITY: '#c77c00', CRITICAL: '#dc3c4d' };

function ChartTooltip({ active, payload, label: title }: { active?: boolean; payload?: Array<{ name: string; value: number; color: string }>; label?: string }) {
  if (!active || !payload?.length) return null;
  return <div className="chart-tooltip"><strong>{title}</strong>{payload.map((item) => <span key={item.name} style={{ color: item.color }}>{item.name}: {item.value}</span>)}</div>;
}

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
  const healthCounts = ['HEALTHY', 'ATTENTION', 'LOW'].map((status) => ({ name: label(status), value: health.filter((seller) => seller.health === status).length, color: healthColor[status] }));
  const questionChartData = questions.slice(0, 8).map((question) => ({
    name: `${question.sellerName} #${question.orderId}`,
    value: Number(question.orderValue),
    priority: question.priority,
    color: priorityColor[question.priority] ?? '#64708b'
  }));

  return <main><header className="hero"><div><p className="eyebrow">Ops Leadership · {session.username}</p><h1>Store health overview</h1><p className="subtitle">Seller risk signals and buyer conversations that require intervention.</p></div><button className="secondary" onClick={() => { clearSession(); window.location.assign('/'); }}>Sign out</button></header>{error && <p className="error">{error}</p>}<section className="metrics ops-summary"><article className="metric"><span>Active sellers</span><strong>{health.length}</strong><small>Monitored with a valid Ops token</small></article><article className="metric"><span>Open buyer questions</span><strong>{questions.length}</strong><small>Across every seller</small></article><article className="metric"><span>At-risk sellers</span><strong>{health.filter((seller) => seller.health !== 'HEALTHY').length}</strong><small>Need operational attention</small></article></section><section className="chart-grid"><article className="panel chart-panel"><div className="panel-heading"><div><p className="eyebrow">Seller portfolio</p><h2>Health distribution</h2></div></div><div className="chart"><ResponsiveContainer width="100%" height={270}><PieChart><Pie data={healthCounts} dataKey="value" nameKey="name" innerRadius={62} outerRadius={96} paddingAngle={4}>{healthCounts.map((entry) => <Cell key={entry.name} fill={entry.color} />)}</Pie><Tooltip content={<ChartTooltip />} /><Legend /></PieChart></ResponsiveContainer></div></article><article className="panel chart-panel"><div className="panel-heading"><div><p className="eyebrow">Seller workload</p><h2>Orders and priority questions</h2></div></div><div className="chart"><ResponsiveContainer width="100%" height={270}><BarChart data={health} margin={{ top: 10, right: 8, left: -18, bottom: 0 }}><XAxis dataKey="sellerName" tickLine={false} axisLine={false} /><YAxis allowDecimals={false} tickLine={false} axisLine={false} /><Tooltip content={<ChartTooltip />} /><Legend /><Bar dataKey="orderCount" name="Orders" fill="#315efb" radius={[5, 5, 0, 0]} /><Bar dataKey="openPriorityQuestions" name="Priority questions" fill="#dc3c4d" radius={[5, 5, 0, 0]} /></BarChart></ResponsiveContainer></div></article></section><section className="panel"><div className="panel-heading"><div><p className="eyebrow">Cross-store queue</p><h2>Open question order value</h2></div><label className="state-control">Sort by<select value={sort} onChange={changeSort}><option value="timeWaiting">Time waiting</option><option value="orderValue">Order value</option><option value="category">Product category</option><option value="keywords">Priority keywords</option></select></label></div><div className="chart queue-chart"><ResponsiveContainer width="100%" height={300}><BarChart data={questionChartData} layout="vertical" margin={{ top: 10, right: 28, left: 20, bottom: 0 }}><XAxis type="number" tickLine={false} axisLine={false} tickFormatter={(value) => `$${value}`} /><YAxis type="category" dataKey="name" width={110} tickLine={false} axisLine={false} /><Tooltip formatter={(value) => [`$${Number(value).toFixed(2)}`, 'Order value']} /><Bar dataKey="value" name="Order value" radius={[0, 5, 5, 0]}>{questionChartData.map((entry) => <Cell key={entry.name} fill={entry.color} />)}</Bar></BarChart></ResponsiveContainer></div><div className="questions">{questions.map((question) => <article className="question" key={question.questionId}><div className="question-main"><div className="question-meta"><span>{question.sellerName}</span><span>Order #{question.orderId}</span><span className={`badge priority-${question.priority.toLowerCase()}`}>{label(question.priority)}</span><span>{new Date(question.waitingSince).toLocaleDateString()}</span></div><p>{question.body}</p></div><strong>${Number(question.orderValue).toFixed(2)}</strong></article>)}{questions.length === 0 && <p className="empty">No open questions.</p>}</div></section></main>;
}