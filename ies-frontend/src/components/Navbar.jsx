import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';
import './Navbar.css';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <header className="navbar">
      <div className="navbar-left">
        <h2 className="navbar-title">Integrated Eligibility System</h2>
      </div>

      <div className="navbar-right">
        <div className="navbar-user-info">
          <span className="navbar-user-name">{user?.name || 'User'}</span>
          <span className="navbar-user-role">{user?.role || ''}</span>
        </div>
        <div className="navbar-avatar">
          {user?.name ? user.name.charAt(0).toUpperCase() : 'U'}
        </div>
        <button className="navbar-logout-btn" onClick={handleLogout}>
          Logout
        </button>
      </div>
    </header>
  );
}