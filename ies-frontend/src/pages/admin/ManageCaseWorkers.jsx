import { useState, useEffect } from 'react';
import { authAPI } from '../../api/endpoints';
import StatusBadge from '../../components/StatusBadge';
import './ManageCaseWorkers.css';

export default function ManageCaseWorkers() {
  const [workers, setWorkers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showModal, setShowModal] = useState(false);

  const [form, setForm] = useState({ name: '', email: '', phoneNumber: '' });
  const [formError, setFormError] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [successMsg, setSuccessMsg] = useState('');

  const [actionLoadingId, setActionLoadingId] = useState(null);

  const fetchWorkers = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await authAPI.getAllCaseWorkers();
      setWorkers(res.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load case workers.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchWorkers();
  }, []);

  const handleFormChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    setFormError('');
    setSubmitting(true);

    try {
      await authAPI.register(form);
      setSuccessMsg(`${form.name} registered successfully. Setup email sent.`);
      setForm({ name: '', email: '', phoneNumber: '' });
      setShowModal(false);
      fetchWorkers();
      setTimeout(() => setSuccessMsg(''), 4000);
    } catch (err) {
      setFormError(err.response?.data?.message || 'Registration failed. Please check the details.');
    } finally {
      setSubmitting(false);
    }
  };

  const handleStatusChange = async (id, newStatus) => {
    setActionLoadingId(id);
    try {
      await authAPI.updateWorkerStatus(id, { status: newStatus });
      setWorkers((prev) =>
        prev.map((w) => (w.id === id ? { ...w, status: newStatus } : w))
      );
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update status.');
    } finally {
      setActionLoadingId(null);
    }
  };

  return (
    <div className="manage-workers">
      <div className="manage-workers-header">
        <div>
          <h1>Manage Case Workers</h1>
          <p>View, register, and manage case worker accounts.</p>
        </div>
        <button className="mw-add-btn" onClick={() => setShowModal(true)}>
          + Register Case Worker
        </button>
      </div>

      {successMsg && <div className="mw-success">{successMsg}</div>}
      {error && <div className="mw-error">{error}</div>}

      <div className="mw-table-card">
        {loading ? (
          <div className="mw-loading">Loading case workers...</div>
        ) : workers.length === 0 ? (
          <div className="mw-empty">No case workers registered yet.</div>
        ) : (
          <table className="mw-table">
            <thead>
              <tr>
                <th>Name</th>
                <th>Email</th>
                <th>Phone</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {workers.map((worker) => (
                <tr key={worker.id}>
                  <td>{worker.name}</td>
                  <td>{worker.email}</td>
                  <td>{worker.phoneNumber}</td>
                  <td><StatusBadge status={worker.status} /></td>
                  <td>
                    <div className="mw-actions">
                      {worker.status !== 'ACTIVE' && (
                        <button
                          className="mw-action-btn mw-action-activate"
                          disabled={actionLoadingId === worker.id}
                          onClick={() => handleStatusChange(worker.id, 'ACTIVE')}
                        >
                          Activate
                        </button>
                      )}
                      {worker.status !== 'INACTIVE' && (
                        <button
                          className="mw-action-btn mw-action-deactivate"
                          disabled={actionLoadingId === worker.id}
                          onClick={() => handleStatusChange(worker.id, 'INACTIVE')}
                        >
                          Deactivate
                        </button>
                      )}
                      {worker.status !== 'LOCKED' && (
                        <button
                          className="mw-action-btn mw-action-lock"
                          disabled={actionLoadingId === worker.id}
                          onClick={() => handleStatusChange(worker.id, 'LOCKED')}
                        >
                          Lock
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {showModal && (
        <div className="mw-modal-overlay" onClick={() => setShowModal(false)}>
          <div className="mw-modal" onClick={(e) => e.stopPropagation()}>
            <div className="mw-modal-header">
              <h2>Register New Case Worker</h2>
              <button className="mw-modal-close" onClick={() => setShowModal(false)}>×</button>
            </div>

            {formError && <div className="mw-error">{formError}</div>}

            <form onSubmit={handleRegister} className="mw-form">
              <div className="form-group">
                <label htmlFor="name">Full Name</label>
                <input
                  id="name"
                  name="name"
                  type="text"
                  value={form.name}
                  onChange={handleFormChange}
                  placeholder="Enter full name"
                  required
                />
              </div>

              <div className="form-group">
                <label htmlFor="email">Email</label>
                <input
                  id="email"
                  name="email"
                  type="email"
                  value={form.email}
                  onChange={handleFormChange}
                  placeholder="worker@example.com"
                  required
                />
              </div>

              <div className="form-group">
                <label htmlFor="phoneNumber">Phone Number</label>
                <input
                  id="phoneNumber"
                  name="phoneNumber"
                  type="text"
                  value={form.phoneNumber}
                  onChange={handleFormChange}
                  placeholder="10-digit phone number"
                  pattern="[0-9]{10}"
                  required
                />
              </div>

              <p className="mw-form-note">
                A temporary password will be generated and a setup link will be emailed to this worker.
              </p>

              <div className="mw-modal-actions">
                <button type="button" className="mw-cancel-btn" onClick={() => setShowModal(false)}>
                  Cancel
                </button>
                <button type="submit" className="mw-submit-btn" disabled={submitting}>
                  {submitting ? 'Registering...' : 'Register'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}