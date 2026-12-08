import { useEffect, useState } from 'react';
import {
  getAdminApplications,
  getAdminCvUrl,
  getAdminOffers,
  updateApplicationDecision
} from '../api.js';

function toDraft(app) {
  return {
    acceptance: app.acceptance === true ? 'true' : app.acceptance === false ? 'false' : '',
    comments: app.comments || ''
  };
}

function renderStatus(acceptance) {
  if (acceptance === true) {
    return <span className="badge badge-success">Selected</span>;
  }
  if (acceptance === false) {
    return <span className="badge badge-danger">Not Selected</span>;
  }
  return <span className="badge badge-neutral">Pending</span>;
}

export default function AdminDashboard({ user, onLogout }) {
  const [offers, setOffers] = useState([]);
  const [applications, setApplications] = useState([]);
  const [drafts, setDrafts] = useState({});
  const [editingId, setEditingId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [savingId, setSavingId] = useState(null);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  async function loadData() {
    setLoading(true);
    setError('');
    try {
      const [offersData, appsData] = await Promise.all([
        getAdminOffers(),
        getAdminApplications()
      ]);
      setOffers(offersData);
      setApplications(appsData);

      const initialDrafts = {};
      for (const app of appsData) {
        initialDrafts[app.id] = toDraft(app);
      }
      setDrafts(initialDrafts);
    } catch (err) {
      setError(err.message || 'Failed to load admin placement data.');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadData();
  }, []);

  function updateDraft(appId, field, value) {
    setDrafts((prev) => ({
      ...prev,
      [appId]: {
        ...prev[appId],
        [field]: value
      }
    }));
  }

  function startEdit(app) {
    setDrafts((prev) => ({
      ...prev,
      [app.id]: toDraft(app)
    }));
    setEditingId(app.id);
  }

  function cancelEdit(app) {
    setDrafts((prev) => ({
      ...prev,
      [app.id]: toDraft(app)
    }));
    setEditingId(null);
  }

  async function handleSave(appId) {
    const draft = drafts[appId];
    const acceptanceValue =
      draft.acceptance === 'true' ? true : draft.acceptance === 'false' ? false : null;

    setSavingId(appId);
    setError('');
    setNotice('');
    try {
      await updateApplicationDecision(appId, acceptanceValue, draft.comments);
      setEditingId(null);
      setNotice('Application decision updated.');
      await loadData();
    } catch (err) {
      setError(err.message || 'Could not update application.');
    } finally {
      setSavingId(null);
    }
  }

  return (
    <div className="page-shell">
      <header className="topbar">
        <div>
          <span className="topbar-title">Academic ERP - Placement Portal</span>
          <span className="topbar-sub">{user.email} (Admin)</span>
        </div>
        <button type="button" className="btn btn-secondary" onClick={onLogout}>
          Sign Out
        </button>
      </header>

      <main className="container">
        {error && <div className="alert alert-error">{error}</div>}
        {notice && <div className="alert alert-success">{notice}</div>}

        {loading && <p className="muted">Loading offers and student applications...</p>}

        {!loading && (
          <>
            <section className="panel">
              <div className="panel-header">
                <h2>All Placement Offers ({offers.length})</h2>
              </div>
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>Organisation</th>
                      <th>Role</th>
                      <th>Min CGPA</th>
                      <th>Domains</th>
                      <th>Specialisations</th>
                      <th>Applications</th>
                      <th>Accepted / Intake</th>
                    </tr>
                  </thead>
                  <tbody>
                    {offers.map((offer) => (
                      <tr key={offer.id}>
                        <td>{offer.organisationName}</td>
                        <td>{offer.profile}</td>
                        <td>{offer.minimumGrade !== null ? Number(offer.minimumGrade).toFixed(2) : 'None'}</td>
                        <td>{offer.eligibleDomains.join(', ')}</td>
                        <td>{offer.eligibleSpecialisations.join(', ')}</td>
                        <td>{offer.appliedCount}</td>
                        <td>{offer.acceptedCount} / {offer.intake}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </section>

            <section className="panel">
              <div className="panel-header">
                <h2>Student Applications ({applications.length})</h2>
              </div>

              {applications.length === 0 ? (
                <p className="muted">No student applications have been submitted yet.</p>
              ) : (
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr>
                        <th>Student</th>
                        <th>Domain / Spec</th>
                        <th>CGPA</th>
                        <th>Offer</th>
                        <th>Student Note</th>
                        <th>CV</th>
                        <th>Decision</th>
                        <th>Comments</th>
                        <th>Action</th>
                      </tr>
                    </thead>
                    <tbody>
                      {applications.map((app) => {
                        const draft = drafts[app.id] || { acceptance: '', comments: '' };
                        const isEditing = app.acceptance === null || editingId === app.id;
                        return (
                          <tr key={app.id}>
                            <td>
                              <div>{app.studentName}</div>
                              <div className="muted">{app.rollNumber}</div>
                            </td>
                            <td>
                              <div>{app.domainProgram || '-'}</div>
                              <div className="muted">{app.specialisationName || '-'}</div>
                            </td>
                            <td>{app.cgpa !== null ? Number(app.cgpa).toFixed(2) : '-'}</td>
                            <td>
                              <div>{app.organisationName}</div>
                              <div className="muted">{app.profile}</div>
                            </td>
                            <td>{app.about || '-'}</td>
                            <td>
                              <a
                                href={getAdminCvUrl(app.id)}
                                target="_blank"
                                rel="noreferrer"
                              >
                                View PDF
                              </a>
                            </td>
                            <td>
                              {isEditing ? (
                                <select
                                  className="table-input"
                                  value={draft.acceptance}
                                  onChange={(e) => updateDraft(app.id, 'acceptance', e.target.value)}
                                >
                                  <option value="">Pending</option>
                                  <option value="true">Selected</option>
                                  <option value="false">Not Selected</option>
                                </select>
                              ) : (
                                renderStatus(app.acceptance)
                              )}
                            </td>
                            <td>
                              {isEditing ? (
                                <input
                                  type="text"
                                  className="table-input"
                                  maxLength={1000}
                                  placeholder="Add review comment..."
                                  value={draft.comments}
                                  onChange={(e) => updateDraft(app.id, 'comments', e.target.value)}
                                />
                              ) : (
                                app.comments || '-'
                              )}
                            </td>
                            <td>
                              {isEditing ? (
                                <div className="action-group">
                                  <button
                                    type="button"
                                    className="btn btn-primary btn-sm"
                                    disabled={savingId === app.id}
                                    onClick={() => handleSave(app.id)}
                                  >
                                    {savingId === app.id ? 'Saving...' : 'Save'}
                                  </button>
                                  {app.acceptance !== null && (
                                    <button
                                      type="button"
                                      className="btn btn-secondary btn-sm"
                                      disabled={savingId === app.id}
                                      onClick={() => cancelEdit(app)}
                                    >
                                      Cancel
                                    </button>
                                  )}
                                </div>
                              ) : (
                                <button
                                  type="button"
                                  className="btn btn-secondary btn-sm"
                                  onClick={() => startEdit(app)}
                                >
                                  Edit
                                </button>
                              )}
                            </td>
                          </tr>
                        );
                      })}
                    </tbody>
                  </table>
                </div>
              )}
            </section>
          </>
        )}
      </main>
    </div>
  );
}
