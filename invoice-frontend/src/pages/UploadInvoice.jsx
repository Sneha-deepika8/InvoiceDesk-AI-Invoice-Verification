import { useRef, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { uploadInvoice, extractInvoice, errorMessage } from '../services/invoiceService';
export default function UploadInvoice({ onUploaded }) {
  const input = useRef(null); const navigate = useNavigate();
  const [file, setFile] = useState(null); const [busy, setBusy] = useState(false); const [error, setError] = useState('');
  const [stage, setStage] = useState('');
  function choose(candidate) {
    setError(''); if (!candidate) return;
    const valid = /\.(pdf|jpe?g|png)$/i.test(candidate.name);
    if (!valid) { setFile(null); setError('Choose a PDF, JPG or PNG invoice.'); return; }
    if (candidate.size > 10 * 1024 * 1024) { setFile(null); setError('The file must be 10 MB or smaller.'); return; }
    setFile(candidate);
  }
  async function submit() {
    if (!file) { setError('Choose an invoice file first.'); return; }
    setBusy(true); setError('');
    try {
      setStage('Uploading document…');
      const invoice = await uploadInvoice(file);
      onUploaded?.();
      setStage('Running extraction…');
      try { await extractInvoice(invoice.id); }
      catch (extractionError) { navigate(`/invoices/${invoice.id}`, { state: { extractionError: errorMessage(extractionError) } }); return; }
      navigate(`/invoices/${invoice.id}`);
    } catch (e) { setError(errorMessage(e)); }
    finally { setBusy(false); setStage(''); }
  }
  return <>
    <div className="page-heading"><div><div className="eyebrow">DOCUMENT INTAKE</div><h1>Upload invoice</h1><p>Submit a supplier invoice for data extraction and verification.</p></div><Link className="btn btn-light" to="/history">View history</Link></div>
    <div className="panel upload-panel"><div className="upload-intro"><div className="upload-symbol">↑</div><div><h2>Upload a supplier invoice</h2><p>Supported formats: PDF, JPG and PNG. Maximum file size: 10 MB.</p></div></div>
      <button type="button" className="dropzone" onClick={() => input.current?.click()} onDragOver={e => e.preventDefault()} onDrop={e => { e.preventDefault(); choose(e.dataTransfer.files?.[0]); }}><span className="drop-icon">⇧</span><strong>Drag and drop your file here</strong><span>or click to browse your computer</span><small>PDF · JPG · PNG</small></button>
      <input ref={input} className="visually-hidden" type="file" accept=".pdf,.jpg,.jpeg,.png,application/pdf,image/jpeg,image/png" onChange={e => choose(e.target.files?.[0])} />
      {file && <div className="file-preview"><div className="file-type">{file.name.toLowerCase().endsWith('.pdf') ? 'PDF' : 'IMG'}</div><div className="file-meta"><strong>{file.name}</strong><small>{(file.size / 1024 / 1024).toFixed(2)} MB</small></div><button className="btn btn-sm btn-light" disabled={busy} onClick={() => { setFile(null); if (input.current) input.current.value = ''; }}>Remove</button></div>}
      {error && <div className="alert alert-danger mt-3">{error}</div>}
      <div className="upload-actions"><button className="btn btn-primary" disabled={!file || busy} onClick={submit}>{busy ? 'Please wait…' : 'Upload and extract invoice'}</button>{busy && <span className="muted">{stage}</span>}</div>
      <div className="process-steps"><div><b>01</b><span>Upload document</span></div><div><b>02</b><span>Extract invoice fields</span></div><div><b>03</b><span>Review and verify</span></div></div>
    </div>
  </>;
}
