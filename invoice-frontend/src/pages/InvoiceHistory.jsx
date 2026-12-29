import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { getInvoices, errorMessage } from '../services/invoiceService';
import InvoiceTable from '../components/InvoiceTable';
export default function InvoiceHistory({ refreshKey }) {
  const [rows, setRows] = useState([]); const [query, setQuery] = useState(''); const [status, setStatus] = useState('ALL');
  const [error, setError] = useState(''); const [loading, setLoading] = useState(true);
  useEffect(() => { let live = true; setLoading(true); getInvoices().then(data => { if (live) { setRows(Array.isArray(data) ? data : []); setError(''); } }).catch(e => live && setError(errorMessage(e))).finally(() => live && setLoading(false)); return () => { live = false; }; }, [refreshKey]);
  const filtered = useMemo(() => rows.filter(i => `${i.invoiceNumber || ''} ${i.vendor?.vendorName || ''} ${i.fileName || ''}`.toLowerCase().includes(query.toLowerCase()) && (status === 'ALL' || i.status === status)), [rows, query, status]);
  return <><div className="page-heading"><div><div className="eyebrow">RECORDS</div><h1>Invoice history</h1><p>Search, filter and open submitted supplier invoices.</p></div><Link className="btn btn-primary" to="/upload">＋ Upload invoice</Link></div>
    {error && <div className="alert alert-danger">{error}</div>}
    <section className="panel"><div className="history-toolbar"><div><h2>All invoices</h2><p>{filtered.length} matching record(s)</p></div><div className="filters"><input className="form-control" placeholder="Search invoice, vendor or file…" value={query} onChange={e => setQuery(e.target.value)} /><select className="form-select" value={status} onChange={e => setStatus(e.target.value)}><option value="ALL">All statuses</option>{['UPLOADED', 'EXTRACTED', 'PENDING_REVIEW', 'APPROVED', 'REJECTED'].map(s => <option key={s} value={s}>{s.replaceAll('_', ' ')}</option>)}</select></div></div>
      {loading ? <div className="loading-line">Loading invoices…</div> : <InvoiceTable items={filtered} />}
    </section></>;
}
