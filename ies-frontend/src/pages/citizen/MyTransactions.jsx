import { useState, useEffect } from 'react';
import { applicationAPI } from '../../api/endpoints';
import StatusBadge from '../../components/StatusBadge';
import './MyTransactions.css';

export default function MyTransactions() {
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [planFilter, setPlanFilter] = useState('ALL');
  const [statusFilter, setStatusFilter] = useState('ALL');

  useEffect(() => {
    const load = async () => {
      setLoading(true);
      setError('');
      try {
        const res = await applicationAPI.getMyApplications();
        setApplications(res.data);
      } catch (err) {
        setError(err.response?.data?.message || 'Failed to load your transactions.');
      } finally {
        setLoading(false);
      }
    };
    load();
  }, []);

  let filteredRows = [...applications];

  if (planFilter !== 'ALL') {
    filteredRows = filteredRows.filter((r) => r.plan?.planName === planFilter);
  }
  if (statusFilter === 'APPROVED') {
    filteredRows = filteredRows.filter((r) => 
      r.status === 'APPROVED' || 
      r.status === 'PAYMENT_PROCESSING' || 
      r.status === 'PAYMENT_DONE' || 
      r.status === 'BENEFIT_ISSUED'
    );
  } else if (statusFilter === 'DENIED') {
    filteredRows = filteredRows.filter((r) => r.status === 'REJECTED');
  }

  const planOptions = [...new Set(applications.map((a) => a.plan?.planName).filter(Boolean))];

  const formatDate = (dateStr) => {
    if (!dateStr) return '—';
    return new Date(dateStr).toLocaleDateString('en-IN', { year: 'numeric', month: 'short', day: 'numeric' });
  };

  const formatCurrency = (amount) => {
    if (amount === null || amount === undefined) return '—';
    return `₹${Number(amount).toLocaleString('en-IN')}`;
  };

  if (loading) {
    return <div className="mt-page"><p className="mt-loading">Loading your transactions...</p></div>;
  }

  return (
    <div className="mt-page">
      <div className="mt-header">
        <h1>My Transactions</h1>
        <p>Track every application you've applied for and its status.</p>
      </div>

      <div className="mt-filters">
        <div className="form-group">
          <label>Plan</label>
          <select value={planFilter} onChange={(e) => setPlanFilter(e.target.value)}>
            <option value="ALL">All Plans</option>
            {planOptions.map((name) => (
              <option key={name} value={name}>{name}</option>
            ))}
          </select>
        </div>
        <div className="form-group">
          <label>Status</label>
          <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
            <option value="ALL">All</option>
            <option value="APPROVED">Approved</option>
            <option value="DENIED">Denied</option>
          </select>
        </div>
      </div>

      {error && <div className="mt-error">{error}</div>}

      <div className="mt-table-card">
        {filteredRows.length === 0 ? (
          <div className="mt-empty">No transactions match this filter.</div>
        ) : (
          <table className="mt-table">
            <thead>
              <tr>
                <th>Application No.</th>
                <th>Plan</th>
                <th>Applied On</th>
                <th>Status</th>
                <th>Benefit Amount</th>
              </tr>
            </thead>
            <tbody>
              {filteredRows.map((row) => (
                <tr key={row.id}>
                  <td className="mt-mono">{row.applicationNumber}</td>
                  <td>{row.plan?.planName || '—'}</td>
                  <td>{formatDate(row.createdAt)}</td>
                  <td><StatusBadge status={row.status} /></td>
                  <td>{formatCurrency(row.plan?.benefitAmount)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}