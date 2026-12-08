import { useEffect, useState } from 'react';
import {
  getEligibleOffers,
  getMyApplications,
  getStudentCvUrl,
  getStudentProfile,
  withdrawApplication
} from '../api.js';
import ApplyModal from './ApplyModal.jsx';

export default function StudentDashboard({ user, onLogout }) {
  const [profile, setProfile] = useState(null);
  const [offers, setOffers] = useState([]);
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [selectedOffer, setSelectedOffer] = useState(null);
  const [showCourses, setShowCourses] = useState(false);
  const [withdrawingId, setWithdrawingId] = useState(null);

  async function loadDashboard() {
    setLoading(true);
    setError('');
    try {
      const [profileData, offersData, appsData] = await Promise.all([
        getStudentProfile(),
        getEligibleOffers(),
        getMyApplications()
      ]);
      setProfile(profileData);
      setOffers(offersData);
      setApplications(appsData);
    } catch (err) {
      setError(err.message || 'Failed to load placement data.');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadDashboard();
  }, []);

  function handleApplicationSubmitted() {
    const orgName = selectedOffer?.organisationName;
    setSelectedOffer(null);
    setNotice(`Application submitted for ${orgName}.`);
    loadDashboard();
  }

  async function handleWithdraw(app) {
    setWithdrawingId(app.id);
    setError('');
    setNotice('');
    try {
      await withdrawApplication(app.id);
      setNotice(`Withdrawn application for ${app.organisationName}.`);
      await loadDashboard();
    } catch (err) {
      setError(err.message || 'Could not withdraw application.');
    } finally {
      setWithdrawingId(null);
    }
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

  return (
    <div className="page-shell">
      <header className="topbar">
        <div>
          <span className="topbar-title">Academic ERP - Placement Portal</span>
          <span className="topbar-sub">{user.email} (Student)</span>
        </div>
        <button type="button" className="btn btn-secondary" onClick={onLogout}>
          Sign Out
        </button>
      </header>

      <main className="container">
        {error && <div className="alert alert-error">{error}</div>}
        {notice && <div className="alert alert-success">{notice}</div>}

        {loading && <p className="muted">Loading student profile and eligible offers...</p>}

        {!loading && profile && (
          <>
            <section className="panel">
              <div className="panel-header">
                <div>
                  <h2>{profile.firstName} {profile.lastName}</h2>
                  <p className="muted">
                    {profile.rollNumber} · {profile.domainProgram} ({profile.domainBatch}) · {profile.specialisationName}
                  </p>
                </div>
                <button
                  type="button"
                  className="btn btn-ghost"
                  onClick={() => setShowCourses((prev) => !prev)}
                >
                  {showCourses ? 'Hide Course Grades' : 'View Course Grades'}
                </button>
              </div>

              <div className="summary-row">
                <div className="stat-box">
                  <span className="stat-label">Computed CGPA</span>
                  <span className="stat-value">{Number(profile.computedCgpa).toFixed(2)}</span>
                </div>
                <div className="stat-box">
                  <span className="stat-label">Completed Credits</span>
                  <span className="stat-value">{profile.totalCredits}</span>
                </div>
                <div className="stat-box">
                  <span className="stat-label">Graduation Year</span>
                  <span className="stat-value">{profile.graduationYear || '-'}</span>
                </div>
                <div className="stat-box">
                  <span className="stat-label">Placement Status</span>
                  <span className="stat-value">
                    {profile.placed
                      ? `Placed (${profile.placedOrganisation})`
                      : 'Open to Apply'}
                  </span>
                </div>
              </div>

              {showCourses && (
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr>
                        <th>Course Code</th>
                        <th>Course Name</th>
                        <th>Credits</th>
                        <th>Grade</th>
                        <th>Grade Points</th>
                      </tr>
                    </thead>
                    <tbody>
                      {profile.courses.map((course) => (
                        <tr key={course.courseCode}>
                          <td>{course.courseCode}</td>
                          <td>{course.courseName}</td>
                          <td>{course.credits}</td>
                          <td>{course.letterGrade}</td>
                          <td>{course.gradePoints !== null ? Number(course.gradePoints).toFixed(2) : '-'}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </section>

            <section className="panel">
              <div className="panel-header">
                <h2>Eligible Placement Offers ({offers.length})</h2>
              </div>

              {offers.length === 0 ? (
                <p className="muted">No placement offers currently match your domain, specialisation, and CGPA.</p>
              ) : (
                <div className="offer-list">
                  {offers.map((offer) => {
                    const full = offer.acceptedCount >= offer.intake;
                    const disabled = offer.alreadyApplied || profile.placed || full;
                    return (
                      <div key={offer.id} className="offer-card">
                        <div className="offer-main">
                          <h3>{offer.organisationName} — {offer.profile}</h3>
                          <p className="muted">{offer.description}</p>
                          <div className="offer-meta">
                            <span>Min CGPA: {offer.minimumGrade !== null ? Number(offer.minimumGrade).toFixed(2) : 'None'}</span>
                            <span>Intake: {offer.acceptedCount} / {offer.intake}</span>
                            <span>Domains: {offer.eligibleDomains.join(', ')}</span>
                            <span>Specialisations: {offer.eligibleSpecialisations.join(', ')}</span>
                          </div>
                        </div>
                        <div className="offer-action">
                          {offer.alreadyApplied ? (
                            <span className="badge badge-success">Applied</span>
                          ) : full ? (
                            <span className="badge badge-neutral">Intake Full</span>
                          ) : (
                            <button
                              type="button"
                              className="btn btn-primary"
                              disabled={disabled}
                              onClick={() => {
                                setNotice('');
                                setSelectedOffer(offer);
                              }}
                            >
                              Apply
                            </button>
                          )}
                        </div>
                      </div>
                    );
                  })}
                </div>
              )}
            </section>

            <section className="panel">
              <div className="panel-header">
                <h2>My Applications ({applications.length})</h2>
              </div>

              {applications.length === 0 ? (
                <p className="muted">You have not submitted any placement applications yet.</p>
              ) : (
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr>
                        <th>Organisation</th>
                        <th>Role</th>
                        <th>Applied On</th>
                        <th>Your Note</th>
                        <th>CV</th>
                        <th>Status</th>
                        <th>Reviewer Comments</th>
                        <th>Action</th>
                      </tr>
                    </thead>
                    <tbody>
                      {applications.map((app) => (
                        <tr key={app.id}>
                          <td>{app.organisationName}</td>
                          <td>{app.profile}</td>
                          <td>{new Date(app.date).toLocaleDateString()}</td>
                          <td>{app.about || '-'}</td>
                          <td>
                            <a
                              href={getStudentCvUrl(app.id)}
                              target="_blank"
                              rel="noreferrer"
                            >
                              View PDF
                            </a>
                          </td>
                          <td>{renderStatus(app.acceptance)}</td>
                          <td>{app.comments || '-'}</td>
                          <td>
                            {app.acceptance === null ? (
                              <button
                                type="button"
                                className="btn btn-secondary"
                                disabled={withdrawingId === app.id}
                                onClick={() => handleWithdraw(app)}
                              >
                                {withdrawingId === app.id ? 'Withdrawing...' : 'Withdraw'}
                              </button>
                            ) : '-'}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </section>
          </>
        )}
      </main>

      {selectedOffer && profile && (
        <ApplyModal
          offer={selectedOffer}
          profile={profile}
          onClose={() => setSelectedOffer(null)}
          onSubmitted={handleApplicationSubmitted}
        />
      )}
    </div>
  );
}
