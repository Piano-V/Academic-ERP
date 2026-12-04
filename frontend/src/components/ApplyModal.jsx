import { useState } from 'react';
import { applyToOffer } from '../api.js';

const MAX_FILE_BYTES = 5 * 1024 * 1024;

export default function ApplyModal({ offer, profile, onClose, onSubmitted }) {
  const [cvFile, setCvFile] = useState(null);
  const [about, setAbout] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');

    if (!cvFile) {
      setError('Please select a PDF file for your CV.');
      return;
    }
    if (!cvFile.name.toLowerCase().endsWith('.pdf')) {
      setError('Only PDF files are accepted.');
      return;
    }
    if (cvFile.size > MAX_FILE_BYTES) {
      setError('CV file size must be 5MB or less.');
      return;
    }

    setSubmitting(true);
    try {
      await applyToOffer(offer.id, cvFile, about);
      onSubmitted();
    } catch (err) {
      setError(err.message || 'Could not submit application.');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="modal-backdrop" role="dialog" aria-modal="true">
      <div className="modal-card">
        <div className="modal-header">
          <div>
            <h2>Apply to {offer.organisationName}</h2>
            <p className="muted">{offer.profile}</p>
          </div>
          <button type="button" className="btn btn-ghost" onClick={onClose} disabled={submitting}>
            Close
          </button>
        </div>

        <div className="auto-details">
          <p className="auto-details-title">Details recorded automatically</p>
          <div className="detail-grid">
            <span><strong>Name:</strong> {profile.firstName} {profile.lastName}</span>
            <span><strong>Roll No:</strong> {profile.rollNumber}</span>
            <span><strong>Domain:</strong> {profile.domainProgram} ({profile.domainBatch})</span>
            <span><strong>Specialisation:</strong> {profile.specialisationName}</span>
            <span><strong>Computed CGPA:</strong> {Number(profile.computedCgpa).toFixed(2)}</span>
            <span><strong>Credits:</strong> {profile.totalCredits}</span>
          </div>
        </div>

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="cv-upload">CV / Resume (PDF, max 5MB) *</label>
            <input
              id="cv-upload"
              type="file"
              accept=".pdf,application/pdf"
              onChange={(e) => {
                setCvFile(e.target.files?.[0] || null);
                setError('');
              }}
            />
          </div>

          <div className="form-group">
            <label htmlFor="about-note">Brief Note (optional)</label>
            <textarea
              id="about-note"
              rows="3"
              maxLength={1000}
              placeholder="Relevant projects, internships, or skills..."
              value={about}
              onChange={(e) => setAbout(e.target.value)}
            />
          </div>

          {error && (
            <div className="alert alert-error" role="alert">
              {error}
            </div>
          )}

          <div className="modal-actions">
            <button type="button" className="btn btn-secondary" onClick={onClose} disabled={submitting}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary" disabled={submitting}>
              {submitting ? 'Submitting...' : 'Submit Application'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
