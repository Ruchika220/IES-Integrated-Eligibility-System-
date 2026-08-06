import { NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import './Sidebar.css';

// Simple inline SVG icons (no external icon library dependency)
const icons = {
  dashboard: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <rect x="3" y="3" width="7" height="7" /><rect x="14" y="3" width="7" height="7" />
      <rect x="14" y="14" width="7" height="7" /><rect x="3" y="14" width="7" height="7" />
    </svg>
  ),
  users: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" /><circle cx="9" cy="7" r="4" />
      <path d="M23 21v-2a4 4 0 0 0-3-3.87" /><path d="M16 3.13a4 4 0 0 1 0 7.75" />
    </svg>
  ),
  citizen: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" /><circle cx="12" cy="7" r="4" />
    </svg>
  ),
  plan: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
      <path d="M14 2v6h6" /><line x1="8" y1="13" x2="16" y2="13" /><line x1="8" y1="17" x2="16" y2="17" />
    </svg>
  ),
  eligibility: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" /><polyline points="22 4 12 14.01 9 11.01" />
    </svg>
  ),
  payment: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <rect x="1" y="4" width="22" height="16" rx="2" /><line x1="1" y1="10" x2="23" y2="10" />
    </svg>
  ),
  report: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M3 3v18h18" /><path d="M18 17V9" /><path d="M13 17V5" /><path d="M8 17v-3" />
    </svg>
  ),
  application: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" /><path d="M14 2v6h6" />
      <path d="M9 15l2 2 4-4" />
    </svg>
  ),
  benefit: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <circle cx="12" cy="8" r="6" /><path d="M15.5 13.5 17 22l-5-3-5 3 1.5-8.5" />
    </svg>
  ),
  status: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <circle cx="12" cy="12" r="10" /><polyline points="12 6 12 12 16 14" />
    </svg>
  ),
};

// Role-based menu configuration
const menuConfig = {
  ADMIN: [
    { label: 'Dashboard', path: '/admin/dashboard', icon: icons.dashboard },
    { label: 'Case Workers', path: '/admin/case-workers', icon: icons.users },
    { label: 'Citizens', path: '/admin/citizens', icon: icons.citizen },
    { label: 'Applications', path: '/admin/applications', icon: icons.application },
    { label: 'Plans', path: '/admin/plans', icon: icons.plan },
    { label: 'Benefits', path: '/admin/benefits', icon: icons.benefit },
    { label: 'Reports', path: '/admin/reports', icon: icons.report },
  ],
  CASE_WORKER: [
    { label: 'Dashboard', path: '/caseworker/dashboard', icon: icons.dashboard },
    { label: 'Citizens', path: '/caseworker/citizens', icon: icons.citizen },
    { label: 'Register Citizen', path: '/caseworker/register-citizen', icon: icons.citizen },
    { label: 'Applications', path: '/caseworker/applications', icon: icons.application },
    { label: 'Manual Application', path: '/caseworker/manual-application', icon: icons.application },
    { label: 'Eligibility', path: '/caseworker/eligibility', icon: icons.eligibility },
  ],
  CITIZEN: [
    { label: 'Dashboard', path: '/citizen/dashboard', icon: icons.dashboard },
    { label: 'My Profile', path: '/citizen/profile', icon: icons.citizen },
    { label: 'Apply for Plan', path: '/citizen/apply', icon: icons.plan },
    { label: 'My Applications', path: '/citizen/applications', icon: icons.application },
    { label: 'My Transactions', path: '/citizen/transactions', icon: icons.status },
  ],
};

export default function Sidebar() {
  const { role } = useAuth();
  const menuItems = menuConfig[role] || [];

  return (
    <aside className="sidebar">
      <div className="sidebar-logo">
        <span className="sidebar-logo-icon">IES</span>
        <span className="sidebar-logo-text">Eligibility System</span>
      </div>

      <nav className="sidebar-nav">
        {menuItems.map((item) => (
          <NavLink
            key={item.path}
            to={item.path}
            className={({ isActive }) =>
              isActive ? 'sidebar-link sidebar-link-active' : 'sidebar-link'
            }
          >
            <span className="sidebar-icon">{item.icon}</span>
            <span className="sidebar-label">{item.label}</span>
          </NavLink>
        ))}
      </nav>
    </aside>
  );
}