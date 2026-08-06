import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { planAPI, applicationAPI } from '../../api/endpoints';
import './BrowsePlans.css';

export default function BrowsePlans() {
  const [plans, setPlans] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [applyingId, setApplyingId] = useState(null);
  const navigate = useNavigate();

  useEffect(() => {
    const fetchPlans = async () => {
      try {
        const res = await planAPI.getActivePlans();
        setPlans(res.data);
      } catch (err) {
        setError(err.response?.data?.message || 'Failed to load available plans.');
      } finally {
        setLoading(false);
      }
    };
    fetchPlans();
  }, []);

  const formatCurrency = (amount) => {
    if (amount === null || amount === undefined) return null;
    return `₹${Number(amount).toLocaleString('en-IN')}`;
  };

  const handleApply = async (plan) => {
    setApplyingId(plan.id);
    setError('');
    try {
      const res = await applicationAPI.createCitizenApplication({ planId: plan.id });
      navigate(`/citizen/applications/${res.data.applicationNumber}`);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to start application. Please try again.');
    } finally {
      setApplyingId(null);
    }
  };

  if (loading) {
    return <div className="bp-page"><p className="bp-loading">Loading available plans...</p></div>;
  }

  return (
    <div className="bp-page">
      <div className="bp-header">
        <h1>Available Benefit Plans</h1>
        <p>Browse plans you may be eligible for and apply.</p>
      </div>

      {error && <div className="bp-error">{error}</div>}

      {plans.length === 0 ? (
        <div className="bp-empty">No plans are currently available.</div>
      ) : (
        <div className="bp-grid">
          {plans.map((plan) => (
            <div className="bp-card" key={plan.id}>
              <div className="bp-card-header">
                <h3>{plan.planName}</h3>
                <span className="bp-category">{plan.planCategory}</span>
              </div>

              {plan.description && <p className="bp-description">{plan.description}</p>}

              <div className="bp-benefit">
                <span className="bp-benefit-label">Benefit Amount</span>
                <span className="bp-benefit-value">{formatCurrency(plan.benefitAmount) || '—'}</span>
              </div>

              {plan.frequency && (
                <div className="bp-frequency">
                  <span className="bp-frequency-label">Frequency : </span>
                  <span className="bp-frequency-value">
                    {plan.frequency === 'MONTHLY' ? 'Monthly' : 'One-time'}
                  </span>
                </div>
              )}

              <div className="bp-criteria">
                <span className="bp-criteria-title">Eligibility Criteria</span>
                <ul>
                  {(plan.minAge || plan.maxAge) && (
                    <li>Age: {plan.minAge ?? 'Any'} - {plan.maxAge ?? 'Any'} years</li>
                  )}
                  {plan.incomeLimit && (
                    <li>Annual income under {formatCurrency(plan.incomeLimit)}</li>
                  )}
                  {plan.employmentRequired && <li>Must be currently employed</li>}
                  {plan.maxChildren !== null && plan.maxChildren !== undefined && (
                    <li>Up to {plan.maxChildren} dependent children</li>
                  )}
                  {!plan.minAge && !plan.maxAge && !plan.incomeLimit && !plan.employmentRequired && plan.maxChildren == null && (
                    <li>No specific criteria — open to all citizens</li>
                  )}
                </ul>
              </div>

              <button className="bp-apply-btn" onClick={() => handleApply(plan)} disabled={applyingId === plan.id}>
                {applyingId === plan.id ? 'Starting Application...' : 'Apply for this Plan'}
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}