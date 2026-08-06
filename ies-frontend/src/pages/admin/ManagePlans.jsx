import { useState, useEffect } from 'react';
import { planAPI } from '../../api/endpoints';
import './ManagePlans.css';

const initialForm = {
  planName: '',
  planCategory: '',
  description: '',
  benefitAmount: '',
  frequency: 'MONTHLY', // Added default frequency
  minAge: '',
  maxAge: '',
  incomeLimit: '',
  employmentRequired: false,
  maxChildren: '',
  active: true,
};

export default function ManagePlans() {
  const [plans, setPlans] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');

  const [showModal, setShowModal] = useState(false);
  const [editingPlan, setEditingPlan] = useState(null);
  const [form, setForm] = useState(initialForm);
  const [formError, setFormError] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [actionLoadingId, setActionLoadingId] = useState(null);

  const fetchPlans = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await planAPI.getAllPlans();
      setPlans(res.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load plans.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchPlans();
  }, []);

  const openCreateModal = () => {
    setEditingPlan(null);
    setForm(initialForm);
    setFormError('');
    setShowModal(true);
  };

  const openEditModal = (plan) => {
    setEditingPlan(plan);
    setForm({
      planName: plan.planName || '',
      planCategory: plan.planCategory || '',
      description: plan.description || '',
      benefitAmount: plan.benefitAmount ?? '',
      frequency: plan.frequency || 'MONTHLY', // Populating frequency on edit
      minAge: plan.minAge ?? '',
      maxAge: plan.maxAge ?? '',
      incomeLimit: plan.incomeLimit ?? '',
      employmentRequired: !!plan.employmentRequired,
      maxChildren: plan.maxChildren ?? '',
      active: plan.active,
    });
    setFormError('');
    setShowModal(true);
  };

  const handleFormChange = (e) => {
    const { name, value, type, checked } = e.target;
    setForm({ ...form, [name]: type === 'checkbox' ? checked : value });
  };

  const buildPayload = () => ({
    planName: form.planName,
    planCategory: form.planCategory,
    description: form.description || null,
    benefitAmount: form.benefitAmount === '' ? null : Number(form.benefitAmount),
    frequency: form.frequency, // Added frequency payload mapping
    minAge: form.minAge === '' ? null : Number(form.minAge),
    maxAge: form.maxAge === '' ? null : Number(form.maxAge),
    incomeLimit: form.incomeLimit === '' ? null : Number(form.incomeLimit),
    employmentRequired: form.employmentRequired,
    maxChildren: form.maxChildren === '' ? null : Number(form.maxChildren),
    active: form.active,
  });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setFormError('');
    setSubmitting(true);

    try {
      const payload = buildPayload();
      if (editingPlan) {
        await planAPI.updatePlan(editingPlan.id, payload);
        setSuccessMsg(`"${form.planName}" updated successfully.`);
      } else {
        await planAPI.createPlan(payload);
        setSuccessMsg(`"${form.planName}" created successfully.`);
      }
      setShowModal(false);
      fetchPlans();
      setTimeout(() => setSuccessMsg(''), 4000);
    } catch (err) {
      setFormError(err.response?.data?.message || 'Failed to save plan. Please check the details.');
    } finally {
      setSubmitting(false);
    }
  };

  const handleToggleActive = async (plan) => {
    setActionLoadingId(plan.id);
    try {
      if (plan.active) {
        await planAPI.deactivatePlan(plan.id);
      } else {
        await planAPI.activatePlan(plan.id);
      }
      setPlans((prev) =>
        prev.map((p) => (p.id === plan.id ? { ...p, active: !p.active } : p))
      );
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update plan status.');
    } finally {
      setActionLoadingId(null);
    }
  };

  const handleDelete = async (plan) => {
    if (!window.confirm(`Delete plan "${plan.planName}"? This cannot be undone.`)) return;
    setActionLoadingId(plan.id);
    try {
      await planAPI.deletePlan(plan.id);
      setPlans((prev) => prev.filter((p) => p.id !== plan.id));
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to delete plan.');
    } finally {
      setActionLoadingId(null);
    }
  };

  const formatCurrency = (amount) => {
    if (amount === null || amount === undefined) return '—';
    return `₹${Number(amount).toLocaleString('en-IN')}`;
  };

  return (
    <div className="mp-page">
      <div className="mp-header">
        <div>
          <h1>Manage Plans</h1>
          <p>Create and manage welfare benefit plans.</p>
        </div>
        <button className="mp-add-btn" onClick={openCreateModal}>+ Create Plan</button>
      </div>

      {successMsg && <div className="mp-success">{successMsg}</div>}
      {error && <div className="mp-error">{error}</div>}

      <div className="mp-table-card">
        {loading ? (
          <div className="mp-loading">Loading plans...</div>
        ) : plans.length === 0 ? (
          <div className="mp-empty">No plans created yet.</div>
        ) : (
          <table className="mp-table">
            <thead>
              <tr>
                <th>Plan Name</th>
                <th>Category</th>
                <th>Benefit Amount</th>
                <th>Frequency</th>
                <th>Age Range</th>
                <th>Income Limit</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {plans.map((plan) => (
                <tr key={plan.id}>
                  <td className="mp-plan-name">{plan.planName}</td>
                  <td>{plan.planCategory}</td>
                  <td>{formatCurrency(plan.benefitAmount)}</td>
                  <td>{plan.frequency || '—'}</td>
                  <td>{plan.minAge ?? '—'} - {plan.maxAge ?? '—'}</td>
                  <td>{formatCurrency(plan.incomeLimit)}</td>
                  <td>
                    <span className={plan.active ? 'mp-tag mp-tag-active' : 'mp-tag mp-tag-inactive'}>
                      {plan.active ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td>
                    <div className="mp-actions">
                      <button className="mp-action-btn" onClick={() => openEditModal(plan)}>Edit</button>
                      <button
                        className="mp-action-btn"
                        disabled={actionLoadingId === plan.id}
                        onClick={() => handleToggleActive(plan)}
                      >
                        {plan.active ? 'Deactivate' : 'Activate'}
                      </button>
                      <button
                        className="mp-action-btn mp-action-delete"
                        disabled={actionLoadingId === plan.id}
                        onClick={() => handleDelete(plan)}
                      >
                        Delete
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {showModal && (
        <div className="mp-modal-overlay" onClick={() => setShowModal(false)}>
          <div className="mp-modal" onClick={(e) => e.stopPropagation()}>
            <div className="mp-modal-header">
              <h2>{editingPlan ? 'Edit Plan' : 'Create New Plan'}</h2>
              <button className="mp-modal-close" onClick={() => setShowModal(false)}>×</button>
            </div>

            {formError && <div className="mp-error">{formError}</div>}

            <form onSubmit={handleSubmit} className="mp-form">
              <div className="form-group">
                <label htmlFor="planName">Plan Name</label>
                <input id="planName" name="planName" type="text" value={form.planName} onChange={handleFormChange} placeholder="e.g. Senior Citizen Pension" required />
              </div>

              <div className="mp-grid">
                <div className="form-group">
                  <label htmlFor="planCategory">Category</label>
                  <input id="planCategory" name="planCategory" type="text" value={form.planCategory} onChange={handleFormChange} placeholder="e.g. Pension, Healthcare" required />
                </div>
                <div className="form-group">
                  <label htmlFor="benefitAmount">Benefit Amount (₹)</label>
                  <input id="benefitAmount" name="benefitAmount" type="number" step="0.01" value={form.benefitAmount} onChange={handleFormChange} placeholder="e.g. 5000" required />
                </div>
              </div>

              {/* Added Frequency Selection Dropdown */}
              <div className="form-group">
                <label htmlFor="frequency">Plan Frequency</label>
                <select id="frequency" name="frequency" value={form.frequency} onChange={handleFormChange} required>
                  <option value="MONTHLY">Monthly</option>
                  <option value="ONCE">Once (One-time)</option>
                </select>
              </div>

              <div className="form-group">
                <label htmlFor="description">Description</label>
                <textarea id="description" name="description" rows="3" value={form.description} onChange={handleFormChange} placeholder="Describe the plan's purpose and rules..." />
              </div>

              <div className="mp-section-title">Eligibility Criteria (Optional)</div>
              <div className="mp-grid">
                <div className="form-group">
                  <label htmlFor="minAge">Min Age</label>
                  <input id="minAge" name="minAge" type="number" value={form.minAge} onChange={handleFormChange} placeholder="e.g. 18" />
                </div>
                <div className="form-group">
                  <label htmlFor="maxAge">Max Age</label>
                  <input id="maxAge" name="maxAge" type="number" value={form.maxAge} onChange={handleFormChange} placeholder="e.g. 60" />
                </div>
                <div className="form-group">
                  <label htmlFor="incomeLimit">Income Limit (₹/month)</label>
                  <input id="incomeLimit" name="incomeLimit" type="number" step="0.01" value={form.incomeLimit} onChange={handleFormChange} placeholder="e.g. 20000" />
                </div>
                <div className="form-group">
                  <label htmlFor="maxChildren">Max Children</label>
                  <input id="maxChildren" name="maxChildren" type="number" value={form.maxChildren} onChange={handleFormChange} placeholder="e.g. 2" />
                </div>
              </div>

              <label className="mp-checkbox-label">
                <input type="checkbox" name="employmentRequired" checked={form.employmentRequired} onChange={handleFormChange} />
                <span>Employment required for eligibility</span>
              </label>

              <label className="mp-checkbox-label">
                <input type="checkbox" name="active" checked={form.active} onChange={handleFormChange} />
                <span>Active (visible to citizens)</span>
              </label>

              <div className="mp-modal-actions">
                <button type="button" className="mp-cancel-btn" onClick={() => setShowModal(false)}>Cancel</button>
                <button type="submit" className="mp-submit-btn" disabled={submitting}>
                  {submitting ? 'Saving...' : editingPlan ? 'Save Changes' : 'Create Plan'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}