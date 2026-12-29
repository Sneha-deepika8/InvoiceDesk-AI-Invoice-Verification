import { Link } from 'react-router-dom';
import StatusBadge from './StatusBadge';
export default function InvoiceTable({ items = [] }) {
  if (!items.length) return <div className="empty-state"><div className="empty-icon">▤</div><strong>No invoices yet</strong><p>Upload a supplier invoice to start extraction and verification.</p><Link className="btn btn-primary btn-sm" to="/upload">Upload invoice</Link></div>;
  return <div className="table-responsive"><table className="table align-middle invoice-table"><thead><tr><th>Invoice number</th><th>Vendor</th><th>Invoice date</th><th>Total amount</th><th>Risk</th><th>Status</th><th /></tr></thead><tbody>
    {items.map(item => <tr key={item.id}><td><strong>{item.invoiceNumber || 'Not extracted'}</strong><small className="d-block text-muted">ID #{item.id}</small></td><td>{item.vendor?.vendorName || 'Unknown vendor'}</td><td>{item.invoiceDate || '—'}</td><td>{item.currency || ''} {item.totalAmount ?? '—'}</td><td><StatusBadge value={item.riskLevel} /></td><td><StatusBadge value={item.status} /></td><td><Link className="btn btn-sm btn-light" to={`/invoices/${item.id}`}>Review</Link></td></tr>)}
  </tbody></table></div>;
}
