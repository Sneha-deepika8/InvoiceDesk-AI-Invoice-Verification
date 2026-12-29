import { NavLink } from 'react-router-dom';
export default function Sidebar() {
  return <aside className="sidebar">
    <div className="brand"><span className="brand-mark">I</span><span>InvoiceDesk</span></div>
    <div className="nav-label">WORKSPACE</div>
    <NavLink end to="/"><span>▦</span> Dashboard</NavLink>
    <NavLink to="/upload"><span>＋</span> Upload invoice</NavLink>
    <NavLink to="/history"><span>▤</span> Invoice history</NavLink>
    <div className="sidebar-note"><strong>AI-assisted checks</strong><small>Human approval is always required.</small></div>
  </aside>;
}
