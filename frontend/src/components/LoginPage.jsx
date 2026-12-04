import { getGoogleLoginUrl } from '../api.js';

export default function LoginPage() {
  const params = new URLSearchParams(window.location.search);
  const errorMessage = params.get('error');

  return (
    <div className="login-wrapper">
      <div className="login-card">
        <p className="portal-label">Academic ERP</p>
        <h1>Placement Portal</h1>
        <p className="muted">
          Sign in with your registered Google account to view eligible placement offers and submit applications.
        </p>

        {errorMessage && (
          <div className="alert alert-error" role="alert">
            {errorMessage}
          </div>
        )}

        <a className="btn btn-primary btn-block" href={getGoogleLoginUrl()}>
          Sign in with Google
        </a>
      </div>
    </div>
  );
}
