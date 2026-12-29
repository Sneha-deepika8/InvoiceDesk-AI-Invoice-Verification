import { useState } from 'react';
import { Routes, Route } from 'react-router-dom';
import Sidebar from './components/Sidebar';
import Navbar from './components/Navbar';
import Dashboard from './pages/Dashboard';
import UploadInvoice from './pages/UploadInvoice';
import InvoiceHistory from './pages/InvoiceHistory';
import InvoiceDetails from './pages/InvoiceDetails';

export default function App() {
  const [refreshKey, setRefreshKey] = useState(0);
  const refresh = () => setRefreshKey(v => v + 1);
  return <div className="app-shell">
    <Sidebar />
    <main className="main-area">
      <Navbar />
      <div className="content">
        <Routes>
          <Route path="/" element={<Dashboard refreshKey={refreshKey} />} />
          <Route path="/upload" element={<UploadInvoice onUploaded={refresh} />} />
          <Route path="/history" element={<InvoiceHistory refreshKey={refreshKey} />} />
          <Route path="/invoices/:id" element={<InvoiceDetails onChanged={refresh} />} />
          <Route path="*" element={<div className="panel"><h3>Page not found</h3><a href="/">Return to dashboard</a></div>} />
        </Routes>
      </div>
    </main>
  </div>;
}
