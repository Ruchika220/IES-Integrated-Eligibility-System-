import { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { applicationAPI, paymentAPI } from '../../api/endpoints';
import StatusBadge from '../../components/StatusBadge';
import './MyApplications.css';

export default function MyApplications() {
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [payingId, setPayingId] = useState(null);
  const [deletingId, setDeletingId] = useState(null);
  
  const [selectedApp, setSelectedApp] = useState(null);
  const [summary, setSummary] = useState(null);
  const [summaryLoading, setSummaryLoading] = useState(false);
  const [summaryError, setSummaryError] = useState('');

  const navigate = useNavigate();

  useEffect(() => {
    fetchApplications();
  }, []);

  const fetchApplications = async () => {
    try {
      const res = await applicationAPI.getMyApplications();
      setApplications(res.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load your applications.');
    } finally {
      setLoading(false);
    }
  };

  const openSummary = async (app) => {
    setSelectedApp(app);
    setSummary(null);
    setSummaryError('');
    setSummaryLoading(true);
    try {
      const res = await applicationAPI.getApplicationSummary(app.applicationNumber);
      setSummary(res.data);
    } catch (err) {
      setSummaryError(err.response?.data?.message || 'Failed to load application summary.');
    } finally {
      setSummaryLoading(false);
    }
  };

  const handlePayNow = async (app) => {
    setPayingId(app.id);
    setError('');
    try {
      const res = await paymentAPI.regeneratePaymentLink(app.applicationNumber);
      navigate(`/citizen/payments/${res.data.data.paymentToken}`);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to start payment. Please try again.');
    } finally {
      setPayingId(null);
    }
  };

  const handleDelete = async (appNumber) => {
    if (!window.confirm('Are you sure you want to delete this draft application?')) return;
    setError('');
    try {
      await applicationAPI.deleteApplication(appNumber);
      setApplications(applications.filter(app => app.applicationNumber !== appNumber));
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to delete application.');
    }
  };

  const formatDate = (dateStr) => {
    if (!dateStr) return '—';
    return new Date(dateStr).toLocaleDateString('en-IN', { year: 'numeric', month: 'short', day: 'numeric' });
  };

  const formatCurrency = (amount) => {
    if (amount === null || amount === undefined) return '—';
    return `₹${Number(amount).toLocaleString('en-IN')}`;
  };

  if (loading) {
    return <div className="ma-page"><p className="ma-loading">Loading your applications...</p></div>;
  }

  return (
    <div className="ma-page">
      <div className="ma-header">
        <div>
          <h1>My Applications</h1>
          <p>Track the status of your benefit plan applications.</p>
        </div>
        <button className="ma-new-btn" onClick={() => navigate('/citizen/apply')}>
          + New Application
        </button>
      </div>

      {error && <div className="ma-error">{error}</div>}

      {applications.length === 0 ? (
        <div className="ma-empty">
          <p>You haven't applied for any plans yet.</p>
          <Link to="/citizen/apply" className="ma-empty-link">Browse Available Plans</Link>
        </div>
      ) : (
        <div className="ma-list">
          {applications.map((app) => (
            <div className="ma-card" key={app.id}>
              <div className="ma-card-main">
                <div className="ma-card-top">
                  <span className="ma-app-number">{app.applicationNumber}</span>
                  <StatusBadge status={app.status} />
                </div>
                <h3>{app.plan?.planName}</h3>
                <p className="ma-card-category">{app.plan?.planCategory}</p>
              </div>
              <div className="ma-card-meta">
                <div className="ma-meta-item">
                  <span className="ma-meta-label">Applied On</span>
                  <span>{formatDate(app.createdAt)}</span>
                </div>

                {app.status === 'DRAFT' ? (
                  <div className="ma-action-group">
                    <button className="ma-continue-btn" onClick={() => navigate(`/citizen/applications/${app.applicationNumber}`)}>
                      Continue Filling
                    </button>
                    <button className="ma-delete-btn" onClick={() => handleDelete(app.applicationNumber)}>
                      Delete
                    </button>
                  </div>
                ) : app.status === 'PAYMENT_PROCESSING' ? (
                  <button className="ma-continue-btn" onClick={() => handlePayNow(app)} disabled={payingId === app.id}>
                    {payingId === app.id ? 'Loading...' : 'Pay Now'}
                  </button>
                ) : (
                  <button className="ma-view-btn" onClick={() => openSummary(app)}>
                    View Details
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Modal matching AllApplications Summary structure */}
      {selectedApp && (
        <div className="ma-modal-overlay" onClick={() => setSelectedApp(null)}>
          <div className="ma-modal" onClick={(e) => e.stopPropagation()}>
            <div className="ma-modal-header">
              <h2>{selectedApp.applicationNumber}</h2>
              <button className="ma-modal-close" onClick={() => setSelectedApp(null)}>&times;</button>
            </div>

            {summaryLoading && <p className="ma-loading">Loading summary...</p>}
            {summaryError && <div className="ma-error">{summaryError}</div>}

            {summary && (
              <div className="ma-modal-body">
                <div className="ma-summary-section">
                  <h4>Application</h4>
                  <div className="ma-detail-row"><span>Citizen</span><span>{summary.application.citizen?.fullName || '—'}</span></div>
                  <div className="ma-detail-row"><span>Plan</span><span>{summary.application.plan?.planName || '—'}</span></div>
                  <div className="ma-detail-row"><span>Status</span><span><StatusBadge status={summary.application.status} /></span></div>
                  <div className="ma-detail-row"><span>Source</span><span>{summary.application.source || '—'}</span></div>
                  <div className="ma-detail-row"><span>Submitted On</span><span>{formatDate(summary.application.updatedAt || summary.application.createdAt)}</span></div>
                </div>

                {summary.income && (
                  <div className="ma-summary-section">
                    <h4>Income Details</h4>
                    <div className="ma-detail-row"><span>Employment Status</span><span>{summary.income.employmentStatus || '—'}</span></div>
                    <div className="ma-detail-row"><span>Salary Income</span><span>{formatCurrency(summary.income.monthlySalaryIncome)}/mo</span></div>
                    <div className="ma-detail-row"><span>Business Income</span><span>{formatCurrency(summary.income.monthlyBusinessIncome)}/mo</span></div>
                    <div className="ma-detail-row"><span>Property Income</span><span>{formatCurrency(summary.income.monthlyPropertyIncome)}/mo</span></div>
                    <div className="ma-detail-row"><span>Other Income</span><span>{formatCurrency(summary.income.monthlyOtherIncome)}/mo</span></div>
                    <div className="ma-detail-row ma-total-row"><span>Total Monthly Income</span><span>{formatCurrency(summary.income.totalMonthlyIncome)}</span></div>
                  </div>
                )}

                {summary.education && (
                  <div className="ma-summary-section">
                    <h4>Education Details</h4>
                    <div className="ma-detail-row"><span>Qualification</span><span>{summary.education.highestQualification || '—'}</span></div>
                    <div className="ma-detail-row"><span>University</span><span>{summary.education.universityName || '—'}</span></div>
                    <div className="ma-detail-row"><span>Passing Year</span><span>{summary.education.passingYear || '—'}</span></div>
                    <div className="ma-detail-row"><span>Percentage</span><span>{summary.education.percentage ? `${summary.education.percentage}%` : '—'}</span></div>
                  </div>
                )}

                {summary.family && (
                  <div className="ma-summary-section">
                    <h4>Family Details</h4>
                    <div className="ma-detail-row"><span>Marital Status</span><span>{summary.family.maritalStatus || '—'}</span></div>
                    {summary.family.spouseName && <div className="ma-detail-row"><span>Spouse Name</span><span>{summary.family.spouseName}</span></div>}
                    <div className="ma-detail-row"><span>Number of Children</span><span>{summary.family.numberOfChildren ?? '—'}</span></div>
                    <div className="ma-detail-row"><span>Total Family Members</span><span>{summary.family.familyMembers ?? '—'}</span></div>
                  </div>
                )}

                {summary.kids && summary.kids.length > 0 && (
                  <div className="ma-summary-section">
                    <h4>Children</h4>
                    {summary.kids.map((kid) => (
                      <div className="ma-detail-row" key={kid.id}>
                        <span>{kid.childName} ({kid.gender})</span>
                        <span>Age {kid.age}</span>
                      </div>
                    ))}
                  </div>
                )}

                {summary.bank && (
                  <div className="ma-summary-section">
                    <h4>Bank Details</h4>
                    <div className="ma-detail-row"><span>Account Holder</span><span>{summary.bank.accountHolderName || '—'}</span></div>
                    <div className="ma-detail-row"><span>Bank</span><span>{summary.bank.bankName || '—'}</span></div>
                    <div className="ma-detail-row"><span>Account Number</span><span>{summary.bank.accountNumber || '—'}</span></div>
                    <div className="ma-detail-row"><span>IFSC</span><span>{summary.bank.ifscCode || '—'}</span></div>
                    <div className="ma-detail-row"><span>Branch</span><span>{summary.bank.branchName || '—'}</span></div>
                  </div>
                )}
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
}