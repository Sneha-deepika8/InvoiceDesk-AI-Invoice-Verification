import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getStats, getInvoices, errorMessage } from '../services/invoiceService';
import InvoiceTable from '../components/InvoiceTable';
const metrics = [
  ['totalInvoices', 'Total invoices', '▤'], ['extractedInvoices', 'Extracted', '✦'],
  ['pendingReview', 'Pending review', '◷'], ['possibleDuplicates', 'Possible duplicates', '⚠'],
  ['approved', 'Approved', '✓'], ['rejected', 'Rejected', '×']
];
export default function Dashboard({ refreshKey }) {
  const [stats, setStats] = useState({}); const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(true); const [error, setError] = useState('');
  useEffect(() => { let live = true; setLoading(true); Promise.all([getStats(), getInvoices()]).then(([s, r]) => { if (live) { setStats(s || {}); setRows(Array.isArray(r) ? r.slice(0, 7) : []); setError(''); } }).catch(e => live && setError(errorMessage(e))).finally(() => live && setLoading(false)); return () => { live = false; }; }, [refreshKey]);
  return <>
    <div className="page-heading"><div><div className="eyebrow">OVERVIEW</div><h1>Dashboard</h1><p>Monitor invoice extraction, verification and review activity.</p></div><Link className="btn btn-primary" to="/upload">＋ Upload invoice</Link></div>
    {error && <div className="alert alert-danger"><strong>Could not load dashboard.</strong> {error}<div className="small mt-1">Check that the Spring Boot backend is running on port 8052.</div></div>}
    <div className="row g-3 metric-grid">{metrics.map(([key, label, icon], index) => <div className="col-6 col-xl-4" key={key}><div className="stat-card"><div className={`metric-icon metric-${index}`}>{icon}</div><div className="metric-label">{label}</div><strong>{loading ? '—' : (stats[key] ?? 0)}</strong></div></div>)}</div>
    <section className="panel"><div className="panel-title"><div><h2>Recent invoices</h2><p>Latest documents submitted for processing.</p></div><Link to="/history">View all invoices →</Link></div>{loading ? <div className="loading-line">Loading invoice records…</div> : <InvoiceTable items={rows} />}</section>
    <div className="notice-strip"><span>ⓘ</span><div><strong>Human review matters</strong><p>AI extraction and automated checks assist clerks. They do not approve invoices or initiate payments.</p></div></div>
  </>;
}
