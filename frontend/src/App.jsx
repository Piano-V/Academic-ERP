import { useEffect, useState } from 'react';
import { getCurrentUser, logout } from './api.js';
import AdminDashboard from './components/AdminDashboard.jsx';
import LoginPage from './components/LoginPage.jsx';
import StudentDashboard from './components/StudentDashboard.jsx';

export default function App() {
  const [user, setUser] = useState(null);
  const [checkingAuth, setCheckingAuth] = useState(true);
  const [authError, setAuthError] = useState('');

  useEffect(() => {
    let active = true;
    getCurrentUser()
      .then((data) => {
        if (active) {
          setUser(data);
        }
      })
      .catch((err) => {
        if (active) {
          setAuthError(err.message || 'Unable to verify session.');
        }
      })
      .finally(() => {
        if (active) {
          setCheckingAuth(false);
        }
      });
    return () => {
      active = false;
    };
  }, []);

  async function handleLogout() {
    await logout().catch(() => {});
    setUser(null);
    window.history.replaceState({}, '', '/');
  }

  if (checkingAuth) {
    return <div className="center-note">Checking session...</div>;
  }

  if (authError) {
    return (
      <div className="login-wrapper">
        <div className="login-card">
          <div className="alert alert-error">{authError}</div>
        </div>
      </div>
    );
  }

  if (!user) {
    return <LoginPage />;
  }

  if (user.role === 'ROLE_STUDENT') {
    return <StudentDashboard user={user} onLogout={handleLogout} />;
  }

  if (user.role === 'ROLE_ADMIN') {
    return <AdminDashboard user={user} onLogout={handleLogout} />;
  }

  return (
    <div className="login-wrapper">
      <div className="login-card">
        <div className="alert alert-error">Unsupported role: {user.role}</div>
        <button type="button" className="btn btn-secondary" onClick={handleLogout}>
          Sign Out
        </button>
      </div>
    </div>
  );
}
