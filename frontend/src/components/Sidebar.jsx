import { NavLink } from 'react-router-dom';
import { useAuth } from '../api/AuthContext';

const navItems = [
  { to: '/dashboard', label: 'Dashboard', icon: '📊' },
  { to: '/clients', label: 'Clients', icon: '👥' },
  { to: '/lawyers', label: 'Lawyers', icon: '⚖️' },
  { to: '/cases', label: 'Cases', icon: '📁' },
  { to: '/hearings', label: 'Hearings', icon: '🏛️' },
];

export default function Sidebar() {
  const { user, logout } = useAuth();

  return (
    <aside className="sidebar">
      <div className="sidebar-brand">
        <span className="brand-icon">⚖</span>
        <div>
          <h1>LawCase</h1>
          <p>Management System</p>
        </div>
      </div>
      <nav className="sidebar-nav">
        {navItems.map((item) => (
          <NavLink
            key={item.to}
            to={item.to}
            className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
          >
            <span className="nav-icon">{item.icon}</span>
            {item.label}
          </NavLink>
        ))}
      </nav>

      {user && (
        <div className="sidebar-footer">
          <div className="user-profile">
            <div className="user-avatar">
              {user.fullName ? user.fullName.charAt(0).toUpperCase() : 'U'}
            </div>
            <div className="user-info">
              <span className="user-name">{user.fullName}</span>
              <span className="user-email">@{user.username}</span>
            </div>
          </div>
          <button onClick={logout} className="btn-logout">
            <span className="logout-icon">🚪</span> Logout
          </button>
        </div>
      )}
    </aside>
  );
}
