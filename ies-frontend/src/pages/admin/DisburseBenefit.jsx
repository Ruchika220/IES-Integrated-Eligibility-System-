import { useState, useEffect } from 'react';
import { applicationAPI, benefitAPI } from '../../api/endpoints';
import StatusBadge from '../../components/StatusBadge';
import './DisburseBenefit.css';

export default function DisburseBenefit() {
  // ---------- Quick search ----------
  const [searchNumber, setSearchNumber] = useState('');
  const [application, setApplication] = useState(null);
  const [result, setResult] = useState(null);
  const [searching, setSearching] = useState(false);
  const [disbursing, setDisbursing] = useState(false);
  const [error, setError] = useState('');

  // ---------- Full tables ----------
  const [applications, setApplications] = useState([]);
  const [benefits, setBenefits] = useState([]);
  const [tableLoading, setTableLoading] = useState(true);
  const [tableError, setTableError] = useState('');
  const [rowDisbursingId, setRowDisbursingId] = useState(null);

  const [bulkRunning, setBulkRunning] = useState(false);
  const [bulkResult, setBulkResult] = useState(null);

  const loadData = async () => {
    setTableLoading(true);
    setTableError('');
    try {
      const [appRes, benefitRes] = await Promise.allSettled([
        applicationAPI.getAllApplications(0, 50),
        benefitAPI.getAllBenefits()
      ]);

      let loadedApps = [];
      if (appRes.status === 'fulfilled') {
        const payload = appRes.value.data;
        loadedApps = payload.content || payload;
        setApplications(loadedApps);
      }

      if (benefitRes.status === 'fulfilled') {
        const payload = benefitRes.value.data;
        const rawBenefits = payload.data || payload;
        
        // Map benefits and attach application number by cross-referencing ID if needed
        const mappedBenefits = rawBenefits.map((b) => {
          let foundAppNo = 
            b.applicationNumber || 
            b.applicationNo || 
            b.appNumber || 
            b.application?.applicationNumber || 
            b.application?.applicationNo;

          // If application number isn't embedded, try matching by foreign key ID
          if (!foundAppNo && (b.applicationId || b.appId)) {
            const matchedApp = loadedApps.find(app => app.id === (b.applicationId || b.appId));
            if (matchedApp) {
              foundAppNo = matchedApp.applicationNumber;
            }
          }

          return { ...b, resolvedAppNumber: foundAppNo };
        });

        setBenefits(mappedBenefits);
      }
    } catch (err) {
      setTableError(err.response?.data?.message || 'Failed to load records.');
    } finally {
      setTableLoading(false);
    }
  };

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    loadData();
  }, []);

  const handleSearch = async (e) => {
    e.preventDefault();
    setError('');
    setApplication(null);
    setResult(null);

    if (!searchNumber.trim()) return;

    setSearching(true);
    try {
      const res = await applicationAPI.getApplication(searchNumber.trim());
      setApplication(res.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Application not found.');
    } finally {
      setSearching(false);
    }
  };

  const canDisburse = application && application.status === 'APPROVED';

  const handleDisburse = async () => {
    setDisbursing(true);
    setError('');
    try {
      const res = await benefitAPI.disburseBenefit(application.applicationNumber);
      setResult(res.data);
      setApplication({ ...application, status: 'BENEFIT_ISSUED' });
      loadData();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to disburse benefit.');
    } finally {
      setDisbursing(false);
    }
  };

  const handleRowDisburse = async (app) => {
    setRowDisbursingId(app.id);
    setTableError('');
    try {
      await benefitAPI.disburseBenefit(app.applicationNumber);
      loadData();
    } catch (err) {
      setTableError(err.response?.data?.message || `Failed to disburse for ${app.applicationNumber}.`);
    } finally {
      setRowDisbursingId(null);
    }
  };

  const handleBulkDisburse = async () => {
    setBulkRunning(true);
    setBulkResult(null);
    setTableError('');
    try {
      const res = await benefitAPI.disburseDueBenefits();
      setBulkResult(res.data);
      loadData();
    } catch (err) {
      setTableError(err.response?.data?.message || 'Failed to run bulk disbursement.');
    } finally {
      setBulkRunning(false);
    }
  };

  const formatCurrency = (amount) => {
    if (amount === null || amount === undefined) return '—';
    return `₹${Number(amount).toLocaleString('en-IN')}`;
  };

  const formatDate = (dateStr) => {
    if (!dateStr) return '—';
    return new Date(dateStr).toLocaleString('en-IN', { year: 'numeric', month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' });
  };

  return (
    <div className="db-page">
      <div className="db-header">
        <h1>Disburse Benefit</h1>
        <p>Search an approved application, or disburse directly from the list below.</p>
      </div>

      <div className="db-bulk-card">
        <div>
          <h3>Send Benefits Due Today</h3>
          <p>Automatically disburses benefits for all applications.</p>
        </div>
        <button className="db-bulk-btn" onClick={handleBulkDisburse} disabled={bulkRunning}>
          {bulkRunning ? 'Processing...' : 'Send Benefit to All Due'}
        </button>
      </div>

      {bulkResult && (
        <div className="db-bulk-result">
          <div className="db-bulk-stat db-bulk-stat-success">
            <span className="db-bulk-stat-number">{bulkResult.totalDisbursed}</span>
            <span>Disbursed</span>
          </div>
          <div className="db-bulk-stat db-bulk-stat-pending">
            <span className="db-bulk-stat-number">{bulkResult.skippedNotYetDueApplicationNumbers.length}</span>
            <span>Not Yet Due</span>
          </div>
          <div className="db-bulk-stat db-bulk-stat-failed">
            <span className="db-bulk-stat-number">{bulkResult.failedApplicationNumbers.length}</span>
            <span>Failed</span>
          </div>
        </div>
      )}

      <form className="db-search-form" onSubmit={handleSearch}>
        <input
          type="text"
          className="db-search-input"
          placeholder="Enter application number (e.g. APP-20260726-316E4A)"
          value={searchNumber}
          onChange={(e) => setSearchNumber(e.target.value)}
        />
        <button type="submit" className="db-search-btn" disabled={searching}>
          {searching ? 'Searching...' : 'Search'}
        </button>
      </form>

      {error && <div className="db-error">{error}</div>}

      {application && (
        <div className="db-card">
          <div className="db-app-summary">
            <div>
              <span className="db-app-number">{application.applicationNumber}</span>
              <h3>{application.plan?.planName}</h3>
              <p className="db-citizen-name">{application.citizen?.fullName}</p>
            </div>
            <StatusBadge status={application.status} />
          </div>

          {!result && !canDisburse && application.status !== 'BENEFIT_ISSUED' && (
            <div className="db-warning">
              This application must be <strong>APPROVED</strong> before its benefit can be disbursed.
              Current status: <strong>{application.status.replace(/_/g, ' ')}</strong>.
            </div>
          )}

          {application.status === 'BENEFIT_ISSUED' && !result && (
            <div className="db-warning">This application's benefit has already been disbursed.</div>
          )}

          {canDisburse && !result && (
            <button className="db-disburse-btn" onClick={handleDisburse} disabled={disbursing}>
              {disbursing ? 'Disbursing...' : `Disburse ${formatCurrency(application.plan?.benefitAmount)}`}
            </button>
          )}

          {result && (
            <div className="db-result">
              <div className="db-result-header">Benefit Disbursed</div>
              <div className="db-detail-row"><span>Amount</span><span>{formatCurrency(result.benefitAmount)}</span></div>
              <div className="db-detail-row"><span>Status</span><span>{result.benefitStatus}</span></div>
              <div className="db-detail-row"><span>Transaction Reference</span><span>{result.transactionReference}</span></div>
              <div className="db-detail-row"><span>Sent At</span><span>{formatDate(result.sentAt)}</span></div>
            </div>
          )}
        </div>
      )}

      {/* --- Section 1: All Applications --- */}
      <div className="db-table-section">
        <h2 className="db-table-title">All Applications</h2>

        {tableError && <div className="db-error">{tableError}</div>}

        <div className="db-table-card">
          {tableLoading ? (
            <div className="db-loading">Loading applications...</div>
          ) : applications.length === 0 ? (
            <div className="db-empty">No applications found.</div>
          ) : (
            <table className="db-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Application No.</th>
                  <th>Citizen</th>
                  <th>Plan</th>
                  <th>Benefit Amount</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {applications.map((app) => {
                  const isIssued = app.status === 'BENEFIT_ISSUED';
                  const canRunFromTable = app.status === 'APPROVED';

                  return (
                    <tr key={app.id}>
                      <td>{app.id}</td>
                      <td className="db-mono">{app.applicationNumber}</td>
                      <td>{app.citizen?.fullName || '—'}</td>
                      <td>{app.plan?.planName || '—'}</td>
                      <td>{formatCurrency(app.plan?.benefitAmount)}</td>
                      <td><StatusBadge status={app.status} /></td>
                      <td>
                        {isIssued ? (
                          <span className="db-tick">✓ Issued</span>
                        ) : canRunFromTable ? (
                          <button
                            className="db-row-run-btn"
                            disabled={rowDisbursingId === app.id}
                            onClick={() => handleRowDisburse(app)}
                          >
                            {rowDisbursingId === app.id ? 'Disbursing...' : 'Disburse'}
                          </button>
                        ) : (
                          <span className="db-not-ready">Not ready</span>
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

      {/* --- Section 2: Benefits Sent History --- */}
      <div className="db-table-section" style={{ marginTop: '40px' }}>
        <h2 className="db-table-title">Benefits Sent History</h2>

        <div className="db-table-card">
          {tableLoading ? (
            <div className="db-loading">Loading benefits history...</div>
          ) : benefits.length === 0 ? (
            <div className="db-empty">No benefits sent yet.</div>
          ) : (
            <table className="db-table">
              <thead>
                <tr>
                  <th>Benefit ID</th>
                  <th>Application No.</th>
                  <th>Transaction Reference</th>
                  <th>Amount</th>
                  <th>Status</th>
                  <th>Sent At</th>
                </tr>
              </thead>
              <tbody>
                {benefits.map((b) => (
                  <tr key={b.id}>
                    <td>{b.id}</td>
                    <td className="db-mono" style={{ fontWeight: '600' }}>
                      {b.resolvedAppNumber || '—'}
                    </td>
                    <td className="db-mono" style={{ fontWeight: '600', color: '#2563eb' }}>
                      {b.transactionReference || '—'}
                    </td>
                    <td>{formatCurrency(b.benefitAmount)}</td>
                    <td><StatusBadge status={b.benefitStatus || 'SUCCESS'} /></td>
                    <td>{formatDate(b.sentAt || b.createdAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>
    </div>
  );
}