import { useState, useEffect } from 'react';
import { applicationAPI } from '../../api/endpoints';
import StatusBadge from '../../components/StatusBadge';
import './AllApplications.css';

const STATUS_OPTIONS = [
  'ALL', 'DRAFT', 'SUBMITTED', 'UNDER_REVIEW', 'ELIGIBILITY_CHECK',
  'APPROVED', 'REJECTED', 'PAYMENT_PROCESSING', 'PAYMENT_DONE', 'BENEFIT_ISSUED',
];

export default function AllApplications() {
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  const [selectedApp, setSelectedApp] = useState(null);
  const [summary, setSummary] = useState(null);
  const [summaryLoading, setSummaryLoading] = useState(false);
  const [summaryError, setSummaryError] = useState('');

  const pageSize = 10;

  const fetchApplications = async () => {
    setLoading(true);
    setError('');
    try {
      const res = statusFilter === 'ALL'
        ? await applicationAPI.getAllApplications(page, pageSize)
        : await applicationAPI.getApplicationsByStatus(statusFilter, page, pageSize);

      setApplications(res.data.content);
      setTotalPages(res.data.totalPages);
      setTotalElements(res.data.totalElements);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load applications.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchApplications();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page, statusFilter]);

  const handleFilterChange = (status) => {
    setStatusFilter(status);
    setPage(0);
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

  const formatDate = (dateStr) => {
    if (!dateStr) return '—';
    return new Date(dateStr).toLocaleDateString('en-IN', { year: 'numeric', month: 'short', day: 'numeric' });
  };

  const formatCurrency = (amount) => {
    if (amount === null || amount === undefined) return '—';
    return `₹${Number(amount).toLocaleString('en-IN')}`;
  };

  return (
    <div className="aa-page">
      <div className="aa-header">
        <div>
          <h1>All Applications</h1>
          <p>{totalElements} total application{totalElements !== 1 ? 's' : ''}</p>
        </div>
        <select className="aa-filter" value={statusFilter} onChange={(e) => handleFilterChange(e.target.value)}>
          {STATUS_OPTIONS.map((s) => (
            <option key={s} value={s}>{s === 'ALL' ? 'All Statuses' : s.replace(/_/g, ' ')}</option>
          ))}
        </select>
      </div>

      {error && <div className="aa-error">{error}</div>}

      <div className="aa-table-card">
        {loading ? (
          <div className="aa-loading">Loading applications...</div>
        ) : applications.length === 0 ? (
          <div className="aa-empty">No applications found for this filter.</div>
        ) : (
          <table className="aa-table">
            <thead>
              <tr>
                <th>Application No.</th>
                <th>Citizen</th>
                <th>Plan</th>
                <th>Source</th>
                <th>Status</th>
                <th>Applied On</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {applications.map((app) => (
                <tr key={app.id}>
                  <td className="aa-mono">{app.applicationNumber}</td>
                  <td>{app.citizen?.fullName || '—'}</td>
                  <td>{app.plan?.planName || '—'}</td>
                  <td>
                    <span className={app.source === 'CITIZEN' ? 'aa-source aa-source-citizen' : 'aa-source aa-source-worker'}>
                      {app.source}
                    </span>
                  </td>
                  <td><StatusBadge status={app.status} /></td>
                  <td>{formatDate(app.createdAt)}</td>
                  <td>
                    <button className="aa-view-link" onClick={() => openSummary(app)}>View</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {totalPages > 1 && (
        <div className="aa-pagination">
          <button disabled={page === 0} onClick={() => setPage((p) => p - 1)}>Previous</button>
          <span>Page {page + 1} of {totalPages}</span>
          <button disabled={page >= totalPages - 1} onClick={() => setPage((p) => p + 1)}>Next</button>
        </div>
      )}

      {selectedApp && (
        <div className="aa-modal-overlay" onClick={() => setSelectedApp(null)}>
          <div className="aa-modal" onClick={(e) => e.stopPropagation()}>
            <div className="aa-modal-header">
              <h2>{selectedApp.applicationNumber}</h2>
              <button className="aa-modal-close" onClick={() => setSelectedApp(null)}>×</button>
            </div>

            {summaryLoading && <p className="aa-loading">Loading summary...</p>}
            {summaryError && <div className="aa-error">{summaryError}</div>}

            {summary && (
              <div className="aa-modal-body">
                <div className="aa-summary-section">
                  <h4>Application</h4>
                  <div className="aa-detail-row"><span>Citizen</span><span>{summary.application.citizen?.fullName}</span></div>
                  <div className="aa-detail-row"><span>Plan</span><span>{summary.application.plan?.planName}</span></div>
                  <div className="aa-detail-row"><span>Status</span><span><StatusBadge status={summary.application.status} /></span></div>
                  <div className="aa-detail-row"><span>Source</span><span>{summary.application.source}</span></div>
                  <div className="aa-detail-row"><span>Submitted On</span><span>{formatDate(summary.application.updatedAt)}</span></div>
                </div>

                {summary.income && (
                  <div className="aa-summary-section">
                    <h4>Income Details</h4>
                    <div className="aa-detail-row"><span>Employment Status</span><span>{summary.income.employmentStatus}</span></div>
                    <div className="aa-detail-row"><span>Salary Income</span><span>{formatCurrency(summary.income.monthlySalaryIncome)}/mo</span></div>
                    <div className="aa-detail-row"><span>Business Income</span><span>{formatCurrency(summary.income.monthlyBusinessIncome)}/mo</span></div>
                    <div className="aa-detail-row"><span>Property Income</span><span>{formatCurrency(summary.income.monthlyPropertyIncome)}/mo</span></div>
                    <div className="aa-detail-row"><span>Other Income</span><span>{formatCurrency(summary.income.monthlyOtherIncome)}/mo</span></div>
                    <div className="aa-detail-row aa-total-row"><span>Total Monthly Income</span><span>{formatCurrency(summary.income.totalMonthlyIncome)}</span></div>
                  </div>
                )}

                {summary.education && (
                  <div className="aa-summary-section">
                    <h4>Education Details</h4>
                    <div className="aa-detail-row"><span>Qualification</span><span>{summary.education.highestQualification}</span></div>
                    <div className="aa-detail-row"><span>University</span><span>{summary.education.universityName}</span></div>
                    <div className="aa-detail-row"><span>Passing Year</span><span>{summary.education.passingYear}</span></div>
                    <div className="aa-detail-row"><span>Percentage</span><span>{summary.education.percentage}%</span></div>
                  </div>
                )}

                {summary.family && (
                  <div className="aa-summary-section">
                    <h4>Family Details</h4>
                    <div className="aa-detail-row"><span>Marital Status</span><span>{summary.family.maritalStatus}</span></div>
                    {summary.family.spouseName && <div className="aa-detail-row"><span>Spouse Name</span><span>{summary.family.spouseName}</span></div>}
                    <div className="aa-detail-row"><span>Number of Children</span><span>{summary.family.numberOfChildren}</span></div>
                    <div className="aa-detail-row"><span>Total Family Members</span><span>{summary.family.familyMembers}</span></div>
                  </div>
                )}

                {summary.kids && summary.kids.length > 0 && (
                  <div className="aa-summary-section">
                    <h4>Children</h4>
                    {summary.kids.map((kid) => (
                      <div className="aa-detail-row" key={kid.id}>
                        <span>{kid.childName} ({kid.gender})</span>
                        <span>Age {kid.age}</span>
                      </div>
                    ))}
                  </div>
                )}

                {summary.bank && (
                  <div className="aa-summary-section">
                    <h4>Bank Details</h4>
                    <div className="aa-detail-row"><span>Account Holder</span><span>{summary.bank.accountHolderName}</span></div>
                    <div className="aa-detail-row"><span>Bank</span><span>{summary.bank.bankName}</span></div>
                    <div className="aa-detail-row"><span>Account Number</span><span>{summary.bank.accountNumber}</span></div>
                    <div className="aa-detail-row"><span>IFSC</span><span>{summary.bank.ifscCode}</span></div>
                    <div className="aa-detail-row"><span>Branch</span><span>{summary.bank.branchName}</span></div>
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