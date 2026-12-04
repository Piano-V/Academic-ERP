import { useEffect, useState } from 'react';
import { getCurrentUser, logout } from './api.js';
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

  return (
    <div className="page-shell">
      <header className="topbar">
        <div>
          <span className="topbar-title">Academic ERP - Placement Portal</span>
          <span className="topbar-sub">{user.email} ({user.role})</span>
        </div>
        <button type="button" className="btn btn-secondary" onClick={handleLogout}>
          Sign Out
        </button>
      </header>
      <main className="container">
        <section className="panel">
          <h2>Admin View</h2>
          <p className="muted">Signed in as Admin. Admin review dashboard will be added in Step 6.</p>
        </section>
      </main>
    </div>
  );
}
