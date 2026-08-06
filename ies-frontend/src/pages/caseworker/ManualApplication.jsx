import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { citizenAPI, planAPI, applicationAPI } from '../../api/endpoints';
import './ManualApplication.css';

export default function ManualApplication() {
  const [citizens, setCitizens] = useState([]);
  const [plans, setPlans] = useState([]);
  const [loadingData, setLoadingData] = useState(true);

  const [citizenSearch, setCitizenSearch] = useState('');
  const [selectedCitizen, setSelectedCitizen] = useState(null);
  const [selectedPlanId, setSelectedPlanId] = useState('');

  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const navigate = useNavigate();

  useEffect(() => {
    const loadData = async () => {
      try {
        const [citizensRes, plansRes] = await Promise.all([
          citizenAPI.getAllCitizens(),
          planAPI.getActivePlans(),
        ]);
        setCitizens(citizensRes.data);
        setPlans(plansRes.data);
      } catch (err) {
        setError(err.response?.data?.message || 'Failed to load citizens or plans.');
      } finally {
        setLoadingData(false);
      }
    };
    loadData();
  }, []);

  const filteredCitizens = citizenSearch.trim()
    ? citizens.filter((c) => {
        const q = citizenSearch.toLowerCase();
        return (
          c.fullName?.toLowerCase().includes(q) ||
          c.citizenNumber?.toLowerCase().includes(q) ||
          c.phoneNumber?.includes(q)
        );
      })
    : [];

  const handleSelectCitizen = (citizen) => {
    setSelectedCitizen(citizen);
    setCitizenSearch('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    if (!selectedCitizen) {
      setError('Please select a citizen.');
      return;
    }
    if (!selectedPlanId) {
      setError('Please select a plan.');
      return;
    }

    setSubmitting(true);
    try {
      const res = await applicationAPI.createManualApplication({
        citizenId: selectedCitizen.id,
        planId: Number(selectedPlanId),
      });
      navigate(`/caseworker/applications/${res.data.applicationNumber}`);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create application.');
    } finally {
      setSubmitting(false);
    }
  };

  if (loadingData) {
    return <div className="man-page"><p className="man-loading">Loading...</p></div>;
  }

  return (
    <div className="man-page">
      <div className="man-header">
        <h1>Manual Application</h1>
        <p>Start an application on behalf of a citizen who cannot apply themselves.</p>
      </div>

      {error && <div className="man-error">{error}</div>}

      <div className="man-card">
        <form className="man-form" onSubmit={handleSubmit}>

          <div className="man-section-title">1. Select Citizen</div>

          {selectedCitizen ? (
            <div className="man-selected-citizen">
              <div>
                <strong>{selectedCitizen.fullName}</strong>
                <span className="man-citizen-meta"> — {selectedCitizen.citizenNumber} — {selectedCitizen.phoneNumber}</span>
              </div>
              <button type="button" className="man-change-btn" onClick={() => setSelectedCitizen(null)}>Change</button>
            </div>
          ) : (
            <>
              <input
                type="text"
                className="man-search"
                placeholder="Search citizen by name, citizen number, or phone..."
                value={citizenSearch}
                onChange={(e) => setCitizenSearch(e.target.value)}
              />
              {citizenSearch.trim() && (
                <div className="man-search-results">
                  {filteredCitizens.length === 0 ? (
                    <div className="man-no-results">No citizens found.</div>
                  ) : (
                    filteredCitizens.slice(0, 6).map((c) => (
                      <div key={c.id} className="man-result-item" onClick={() => handleSelectCitizen(c)}>
                        <strong>{c.fullName}</strong>
                        <span>{c.citizenNumber} — {c.phoneNumber}</span>
                      </div>
                    ))
                  )}
                </div>
              )}
            </>
          )}

          <div className="man-section-title">2. Select Plan</div>
          <div className="form-group">
            <select value={selectedPlanId} onChange={(e) => setSelectedPlanId(e.target.value)} required>
              <option value="">Select a plan</option>
              {plans.map((plan) => (
                <option key={plan.id} value={plan.id}>{plan.planName} — {plan.planCategory}</option>
              ))}
            </select>
          </div>

          <button type="submit" className="man-submit-btn" disabled={submitting || !selectedCitizen || !selectedPlanId}>
            {submitting ? 'Creating Application...' : 'Start Application'}
          </button>
        </form>
      </div>
    </div>
  );
}