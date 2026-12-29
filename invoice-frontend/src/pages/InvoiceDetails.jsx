import { useEffect, useState } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import { getInvoice, extractInvoice, updateInvoice, verifyInvoice, approveInvoice, rejectInvoice, fileUrl, errorMessage } from '../services/invoiceService';
import StatusBadge from '../components/StatusBadge';
const blankForm = { vendorName: '', vendorAddress: '', invoiceNumber: '', invoiceDate: '', dueDate: '', currency: 'INR', subtotal: '', taxAmount: '', totalAmount: '', items: [] };
function toForm(invoice) { return { vendorName: invoice.vendor?.vendorName || '', vendorAddress: invoice.vendor?.vendorAddress || '', invoiceNumber: invoice.invoiceNumber || '', invoiceDate: invoice.invoiceDate || '', dueDate: invoice.dueDate || '', currency: invoice.currency || 'INR', subtotal: invoice.subtotal ?? '', taxAmount: invoice.taxAmount ?? '', totalAmount: invoice.totalAmount ?? '', items: (invoice.items || []).map(x => ({ description: x.description || '', quantity: x.quantity ?? '', unitPrice: x.unitPrice ?? '', taxPercentage: x.taxPercentage ?? '', lineTotal: x.lineTotal ?? '' })) }; }
export default function InvoiceDetails({ onChanged }) {
  const { id } = useParams(); const location = useLocation();
  const [invoice, setInvoice] = useState(null); const [form, setForm] = useState(blankForm); const [result, setResult] = useState(null);
  const [busy, setBusy] = useState(false); const [message, setMessage] = useState(location.state?.extractionError || ''); const [error, setError] = useState('');
  async function load() { const data = await getInvoice(id); setInvoice(data); setForm(toForm(data)); }
  useEffect(() => { let live = true; getInvoice(id).then(data => { if (live) { setInvoice(data); setForm(toForm(data)); } }).catch(e => live && setError(errorMessage(e))); return () => { live = false; }; }, [id]);
  function setField(key, value) { setForm(old => ({ ...old, [key]: value })); }
  function setItem(index, key, value) { setForm(old => ({ ...old, items: old.items.map((item, i) => i === index ? { ...item, [key]: value } : item) })); }
  function addItem() { setForm(old => ({ ...old, items: [...old.items, { description: '', quantity: '', unitPrice: '', taxPercentage: '', lineTotal: '' }] })); }
  function removeItem(index) { setForm(old => ({ ...old, items: old.items.filter((_, i) => i !== index) })); }
  async function action(fn, successText, captureResult = false) {
    setBusy(true); setError(''); setMessage('');
    try { const response = await fn(); if (captureResult) setResult(response); await load(); setMessage(successText); onChanged?.(); }
    catch (e) { setError(errorMessage(e)); }
    finally { setBusy(false); }
  }
  async function save() {
    const payload = { ...form, subtotal: form.subtotal === '' ? null : form.subtotal, taxAmount: form.taxAmount === '' ? null : form.taxAmount, totalAmount: form.totalAmount === '' ? null : form.totalAmount, items: form.items.map(x => ({ ...x, quantity: x.quantity === '' ? null : x.quantity, unitPrice: x.unitPrice === '' ? null : x.unitPrice, taxPercentage: x.taxPercentage === '' ? null : x.taxPercentage, lineTotal: x.lineTotal === '' ? null : x.lineTotal })) };
    await action(() => updateInvoice(id, payload), 'Invoice details saved. Run verification again to refresh the risk result.');
  }
  if (error && !invoice) return <div className="alert alert-danger">{error} <Link to="/history">Back to invoice history</Link></div>;
  if (!invoice) return <div className="loading-line">Loading invoice details…</div>;
  const field = (label, key, type = 'text') => <div className="col-md-6"><label className="form-label">{label}</label><input className="form-control" type={type} value={form[key] ?? ''} onChange={e => setField(key, e.target.value)} /></div>;
  return <><div className="page-heading"><div><div className="eyebrow">INVOICE REVIEW · ID #{invoice.id}</div><h1>{invoice.invoiceNumber || invoice.fileName || `Invoice #${invoice.id}`}</h1><p>Review extracted information, correct fields and run verification before a decision.</p></div><div className="heading-badges"><StatusBadge value={invoice.status} /><StatusBadge value={invoice.riskLevel} /></div></div>
    {message && <div className="alert alert-info">{message}</div>}{error && <div className="alert alert-danger">{error}</div>}
    <div className="detail-grid"><div className="detail-main"><section className="panel"><div className="panel-title"><div><h2>Extracted invoice information</h2><p>Check the values against the original document.</p></div><span className="muted small">{invoice.extractionStatus || 'PENDING'}</span></div>
      <div className="row g-3">{field('Vendor name', 'vendorName')}{field('Invoice number', 'invoiceNumber')}{field('Invoice date', 'invoiceDate', 'date')}{field('Due date', 'dueDate', 'date')}{field('Currency', 'currency')}{field('Subtotal', 'subtotal', 'number')}{field('Tax amount', 'taxAmount', 'number')}{field('Total amount', 'totalAmount', 'number')}<div className="col-12"><label className="form-label">Vendor address</label><textarea className="form-control" rows="2" value={form.vendorAddress} onChange={e => setField('vendorAddress', e.target.value)} /></div></div>
      <div className="line-items-heading"><div><h3>Line items</h3><p>Review item descriptions and amounts.</p></div><button className="btn btn-sm btn-outline-primary" onClick={addItem}>＋ Add item</button></div>
      {form.items.length === 0 ? <div className="muted small py-3">No line items were extracted. You can add them manually.</div> : form.items.map((item, index) => <div className="item-editor" key={index}><div className="item-editor-top"><strong>Item {index + 1}</strong><button className="btn btn-sm btn-link text-danger" onClick={() => removeItem(index)}>Remove</button></div><div className="row g-2"><div className="col-md-12"><input className="form-control" placeholder="Description" value={item.description} onChange={e => setItem(index, 'description', e.target.value)} /></div><div className="col-6 col-md-3"><label className="form-label">Quantity</label><input className="form-control" type="number" step="any" value={item.quantity} onChange={e => setItem(index, 'quantity', e.target.value)} /></div><div className="col-6 col-md-3"><label className="form-label">Unit price</label><input className="form-control" type="number" step="any" value={item.unitPrice} onChange={e => setItem(index, 'unitPrice', e.target.value)} /></div><div className="col-6 col-md-3"><label className="form-label">Tax %</label><input className="form-control" type="number" step="any" value={item.taxPercentage} onChange={e => setItem(index, 'taxPercentage', e.target.value)} /></div><div className="col-6 col-md-3"><label className="form-label">Line total</label><input className="form-control" type="number" step="any" value={item.lineTotal} onChange={e => setItem(index, 'lineTotal', e.target.value)} /></div></div></div>)}
      <div className="form-footer"><button className="btn btn-primary" disabled={busy} onClick={save}>Save changes</button><button className="btn btn-outline-secondary" disabled={busy} onClick={() => action(() => extractInvoice(id), 'Extraction completed.')}>Run extraction again</button></div>
    </section></div>
    <aside className="detail-side"><section className="panel mb-3"><h2>Original document</h2><p className="muted small">{invoice.fileName || 'Uploaded invoice file'}</p><a className="btn btn-outline-secondary w-100" href={fileUrl(id)} target="_blank" rel="noreferrer">↗ Open original invoice</a></section>
      <section className="panel"><h2>Verification and decision</h2><p className="muted small">Run automated checks after reviewing or editing the extracted fields.</p><button className="btn btn-primary w-100 mb-3" disabled={busy} onClick={() => action(() => verifyInvoice(id), 'Verification completed.', true)}>{busy ? 'Processing…' : 'Run verification'}</button>
        {result && <div className="verification-result"><div className="result-head">Latest verification <StatusBadge value={result.riskLevel} /></div><p>{result.verificationMessage || 'Verification completed.'}</p><div className="small">Calculation: <strong>{result.calculationValid ? 'Passed' : 'Needs review'}</strong></div><div className="small">Duplicate detected: <strong>{result.duplicateDetected ? 'Yes' : 'No'}</strong></div>{result.missingFields && <div className="small mt-1">Missing fields: {result.missingFields}</div>}</div>}
        {invoice.isDuplicate && <div className="alert alert-danger small mt-2">Possible duplicate detected. Approval is blocked.</div>}
        <button className="btn btn-success w-100 mb-2" disabled={busy || invoice.riskLevel !== 'LOW' || invoice.isDuplicate || invoice.status === 'APPROVED'} onClick={() => action(() => approveInvoice(id), 'Invoice manually approved.')}>Human approve invoice</button>
        <button className="btn btn-outline-danger w-100" disabled={busy || invoice.status === 'REJECTED'} onClick={() => action(() => rejectInvoice(id), 'Invoice rejected.')}>Reject invoice</button>
        <div className="human-rule">AI does not approve or pay invoices. A human clerk makes the final decision.</div>
      </section></aside></div>
  </>;
}
