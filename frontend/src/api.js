const API_BASE = import.meta.env.VITE_API_URL || 'http://localhost:8080';

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    credentials: 'include',
    ...options
  });

  if (response.status === 204) {
    return null;
  }

  const contentType = response.headers.get('content-type') || '';
  const data = contentType.includes('application/json')
    ? await response.json().catch(() => null)
    : null;

  if (!response.ok) {
    const err = new Error(data?.message || `Request failed (${response.status})`);
    err.status = response.status;
    throw err;
  }

  return data;
}

export function getGoogleLoginUrl() {
  return `${API_BASE}/oauth2/authorization/google`;
}

export async function getCurrentUser() {
  try {
    return await request('/api/auth/me');
  } catch (err) {
    if (err.status === 401) {
      return null;
    }
    throw err;
  }
}

export function logout() {
  return request('/api/auth/logout', { method: 'POST' });
}

export function getStudentProfile() {
  return request('/api/student/profile');
}

export function getEligibleOffers() {
  return request('/api/student/offers');
}

export function getMyApplications() {
  return request('/api/student/applications');
}

export function applyToOffer(placementId, cvFile, about) {
  const formData = new FormData();
  formData.append('cv', cvFile);
  if (about && about.trim()) {
    formData.append('about', about.trim());
  }
  return request(`/api/student/offers/${placementId}/apply`, {
    method: 'POST',
    body: formData
  });
}

export function getStudentCvUrl(applicationId) {
  return `${API_BASE}/api/student/applications/${applicationId}/cv`;
}

export function withdrawApplication(applicationId) {
  return request(`/api/student/applications/${applicationId}`, { method: 'DELETE' });
}

export function getAdminOffers() {
  return request('/api/admin/offers');
}

export function getAdminApplications() {
  return request('/api/admin/applications');
}

export function updateApplicationDecision(applicationId, acceptance, comments) {
  return request(`/api/admin/applications/${applicationId}`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ acceptance, comments })
  });
}

export function getAdminCvUrl(applicationId) {
  return `${API_BASE}/api/admin/applications/${applicationId}/cv`;
}
