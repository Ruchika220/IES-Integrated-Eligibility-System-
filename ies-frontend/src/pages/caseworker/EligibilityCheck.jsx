import { useState, useEffect, useCallback } from 'react';
import { applicationAPI, eligibilityAPI } from '../../api/endpoints';
import StatusBadge from '../../components/StatusBadge';
import './EligibilityCheck.css';

export default function EligibilityCheck() {
  // ---------- Quick search (single application) ----------
  const [searchNumber, setSearchNumber] = useState('');
  const [application, setApplication] = useState(null);
  const [existingResult, setExistingResult] = useState(null);
  const [newResult, setNewResult] = useState(null);
  const [searching, setSearching] = useState(false);
  const [evaluating, setEvaluating] = useState(false);
  const [error, setError] = useState('');

  // ---------- Full applications table ----------
  const [applications, setApplications] = useState([]);
  const [eligibilityMap, setEligibilityMap] = useState({}); // { applicationNumber: EligibilityResponse | null }
  const [tableLoading, setTableLoading] = useState(true);
  const [tableError, setTableError] = useState('');
  const [rowEvaluatingId, setRowEvaluatingId] = useState(null);

  const loadApplications = useCallback(async () => {
    setTableLoading(true);
    setTableError('');
    try {
      const res = await applicationAPI.getAllApplications(0, 50);
      const apps = res.data.content;
      setApplications(apps);

      // Check eligibility status for each application in parallel
      const results = await Promise.all(
        apps.map(async (app) => {
          try {
            const r = await eligibilityAPI.getByApplicationNumber(app.applicationNumber);
            return [app.applicationNumber, r.data];
          } catch {
            return [app.applicationNumber, null];
          }
        })
      );
      setEligibilityMap(Object.fromEntries(results));
    } catch (err) {
      setTableError(err.response?.data?.message || 'Failed to load applications.');
    } finally {
      setTableLoading(false);
    }
  }, []);

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    loadApplications();
  }, [loadApplications]);

  const handleSearch = async (e) => {
    e.preventDefault();
    setError('');
    setApplication(null);
    setExistingResult(null);
    setNewResult(null);

    if (!searchNumber.trim()) return;

    setSearching(true);
    try {
      const res = await applicationAPI.getApplication(searchNumber.trim());
      setApplication(res.data);

      try {
        const resultRes = await eligibilityAPI.getByApplicationNumber(searchNumber.trim());
        setExistingResult(resultRes.data);
      } catch {
        // Not evaluated yet — fine
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Application not found.');
    } finally {
      setSearching(false);
    }
  };

  const canEvaluate = application && application.status === 'PAYMENT_DONE' && !existingResult;

  const handleEvaluate = async () => {
    setEvaluating(true);
    setError('');
    try {
      const res = await eligibilityAPI.evaluate(application.applicationNumber);
      setNewResult(res.data);
      setEligibilityMap((prev) => ({ ...prev, [application.applicationNumber]: res.data }));
      setApplications((prev) =>
        prev.map((a) => (a.applicationNumber === application.applicationNumber
          ? { ...a, status: res.data.status === 'APPROVED' ? 'APPROVED' : 'REJECTED' }
          : a))
      );
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to evaluate eligibility.');
    } finally {
      setEvaluating(false);
    }
  };

  const handleRowEvaluate = async (app) => {
    setRowEvaluatingId(app.id);
    setTableError('');
    try {
      const res = await eligibilityAPI.evaluate(app.applicationNumber);
      setEligibilityMap((prev) => ({ ...prev, [app.applicationNumber]: res.data }));
      setApplications((prev) =>
        prev.map((a) => (a.id === app.id
          ? { ...a, status: res.data.status === 'APPROVED' ? 'APPROVED' : 'REJECTED' }
          : a))
      );
    } catch (err) {
      setTableError(err.response?.data?.message || `Failed to evaluate ${app.applicationNumber}.`);
    } finally {
      setRowEvaluatingId(null);
    }
  };

  const formatCurrency = (amount) => {
    if (amount === null || amount === undefined) return '—';
    return `₹${Number(amount).toLocaleString('en-IN')}`;
  };

  const result = newResult || existingResult;

  return (
    <div className="ec-page">
      <div className="ec-header">
        <h1>Eligibility Check</h1>
        <p>Search a specific application, or run checks directly from the list below.</p>
      </div>

      <form className="ec-search-form" onSubmit={handleSearch}>
        <input
          type="text"
          className="ec-search-input"
          placeholder="Enter application number (e.g. APP-20260726-316E4A)"
          value={searchNumber}
          onChange={(e) => setSearchNumber(e.target.value)}
        />
        <button type="submit" className="ec-search-btn" disabled={searching}>
          {searching ? 'Searching...' : 'Search'}
        </button>
      </form>

      {error && <div className="ec-error">{error}</div>}

      {application && (
        <div className="ec-card">
          <div className="ec-app-summary">
            <div>
              <span className="ec-app-number">{application.applicationNumber}</span>
              <h3>{application.plan?.planName}</h3>
              <p className="ec-citizen-name">{application.citizen?.fullName}</p>
            </div>
            <StatusBadge status={application.status} />
          </div>

          {!existingResult && application.status !== 'PAYMENT_DONE' && (
            <div className="ec-warning">
              This application&apos;s payment is not yet completed (current status: <strong>{application.status.replace(/_/g, ' ')}</strong>).
              Running the eligibility check now will automatically deny it due to incomplete payment. Wait until payment is done before evaluating.
            </div>
          )}

          {!existingResult && (
            <button className="ec-evaluate-btn" onClick={handleEvaluate} disabled={evaluating || !canEvaluate}>
              {evaluating ? 'Evaluating...' : 'Run Eligibility Check'}
            </button>
          )}

          {result && (
            <div className={result.status === 'APPROVED' ? 'ec-result ec-result-approved' : 'ec-result ec-result-denied'}>
              <div className="ec-result-header">
                <span className="ec-result-status">{result.status}</span>
              </div>
              {result.status === 'APPROVED' ? (
                <p className="ec-result-detail">Benefit Amount: <strong>{formatCurrency(result.benefitAmount)}</strong></p>
              ) : (
                <p className="ec-result-detail">Reason: {result.denialReason}</p>
              )}
            </div>
          )}
        </div>
      )}

      <div className="ec-table-section">
        <h2 className="ec-table-title">All Applications</h2>

        {tableError && <div className="ec-error">{tableError}</div>}

        <div className="ec-table-card">
          {tableLoading ? (
            <div className="ec-loading">Loading applications...</div>
          ) : applications.length === 0 ? (
            <div className="ec-empty">No applications found.</div>
          ) : (
            <table className="ec-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Application No.</th>
                  <th>Citizen</th>
                  <th>Plan</th>
                  <th>Source</th>
                  <th>Status</th>
                  <th>Eligibility</th>
                </tr>
              </thead>
              <tbody>
                {applications.map((app) => {
                  const evalResult = eligibilityMap[app.applicationNumber];
                  const isChecked = !!evalResult;
                  const canRunFromTable = app.status === 'PAYMENT_DONE' && !isChecked;

                  return (
                    <tr key={app.id}>
                      <td>{app.id}</td>
                      <td className="ec-mono">{app.applicationNumber}</td>
                      <td>{app.citizen?.fullName || '—'}</td>
                      <td>{app.plan?.planName || '—'}</td>
                      <td>
                        <span className={app.source === 'CITIZEN' ? 'ec-source ec-source-citizen' : 'ec-source ec-source-worker'}>
                          {app.source}
                        </span>
                      </td>
                      <td><StatusBadge status={app.status} /></td>
                      <td>
                        {isChecked ? (
                          <span className={evalResult.status === 'APPROVED' ? 'ec-tick ec-tick-approved' : 'ec-tick ec-tick-denied'}>
                            {evalResult.status === 'APPROVED' ? '✓ Approved' : '✕ Denied'}
                          </span>
                        ) : canRunFromTable ? (
                          <button
                            className="ec-row-run-btn"
                            disabled={rowEvaluatingId === app.id}
                            onClick={() => handleRowEvaluate(app)}
                          >
                            {rowEvaluatingId === app.id ? 'Running...' : 'Run Eligibility'}
                          </button>
                        ) : (
                          <span className="ec-not-ready">Not ready</span>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          )}
        </div>
      </div>
    </div>
  );
}