import { useState, useEffect, useCallback } from 'react';
import { reportAPI } from '../../api/endpoints';
import StatusBadge from '../../components/StatusBadge';
import jsPDF from 'jspdf';
import autoTable from 'jspdf-autotable';
import * as XLSX from 'xlsx';
import './ReportGeneration.css';

const initialFilter = {
  citizenSearch: '',
  appliedBy: 'ALL',
  statusGroup: 'ALL',
  planId: '',
  fromDate: '',
  toDate: '',
  scope: 'SUMMARY',
};

export default function ReportGeneration() {
  const [filter, setFilter] = useState(initialFilter);
  const [plans, setPlans] = useState([]);
  const [rows, setRows] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    reportAPI.getAllPlans().then((res) => setPlans(res.data)).catch(() => {});
  }, []);

  const generateReport = useCallback(async () => {
    setError('');
    setLoading(true);
    try {
      const payload = {
        ...filter,
        planId: filter.planId ? Number(filter.planId) : null,
        fromDate: filter.fromDate || null,
        toDate: filter.toDate || null,
      };
      const res = await reportAPI.generateReport(payload);
      setRows(res.data.rows);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to generate report.');
    } finally {
      setLoading(false);
    }
  }, [filter]);

  // Auto-generate report whenever any filter changes (debounced to avoid
  // firing on every keystroke while typing in the citizen search box)
  useEffect(() => {
    const timer = setTimeout(() => {
      generateReport();
    }, 500);
    return () => clearTimeout(timer);
  }, [generateReport]);

  const handleChange = (e) => {
    setFilter({ ...filter, [e.target.name]: e.target.value });
  };

  const handleGenerate = async (e) => {
    e.preventDefault();
    await generateReport();
  };

  const handleReset = () => {
    setFilter(initialFilter);
    setRows(null);
    setError('');
  };

  const formatDate = (dateStr) => {
    if (!dateStr) return '—';
    return new Date(dateStr).toLocaleDateString('en-IN', { year: 'numeric', month: 'short', day: 'numeric' });
  };

  const formatCurrency = (amount) => {
    if (amount === null || amount === undefined) return '—';
    return `₹${Number(amount).toLocaleString('en-IN')}`;
  };

  // Build the visible column set based on selected scope
  const getColumns = () => {
    const base = [
      { key: 'applicationNumber', label: 'Application No.' },
      { key: 'citizenName', label: 'Citizen' },
      { key: 'planName', label: 'Plan' },
      { key: 'source', label: 'Applied By' },
      { key: 'status', label: 'Status' },
      { key: 'appliedOn', label: 'Applied On', isDate: true },
    ];
    const eligibility = [
      { key: 'eligibilityStatus', label: 'Eligibility' },
      { key: 'eligibilityBenefitAmount', label: 'Eligible Amount', isCurrency: true },
      { key: 'eligibilityDenialReason', label: 'Denial Reason' },
    ];
    const payment = [
      { key: 'paymentStatus', label: 'Payment Status' },
      { key: 'paymentMethod', label: 'Payment Method' },
      { key: 'processingFee', label: 'Processing Fee', isCurrency: true },
      { key: 'bankTransactionReference', label: 'Bank Ref.' },
      { key: 'paidAt', label: 'Paid At', isDate: true },
    ];
    const benefit = [
      { key: 'benefitStatus', label: 'Benefit Status' },
      { key: 'benefitAmount', label: 'Benefit Amount', isCurrency: true },
      { key: 'benefitTransactionReference', label: 'Benefit Ref.' },
      { key: 'benefitSentAt', label: 'Sent At', isDate: true },
    ];

    if (filter.scope === 'ELIGIBILITY') return [...base, ...eligibility];
    if (filter.scope === 'PAYMENT') return [...base, ...payment];
    if (filter.scope === 'BENEFIT') return [...base, ...benefit];
    if (filter.scope === 'FULL') return [...base, ...eligibility, ...payment, ...benefit];
    return base;
  };

  const columns = getColumns();

  const formatCell = (row, col) => {
    const val = row[col.key];
    if (col.isDate) return formatDate(val);
    if (col.isCurrency) return formatCurrency(val);
    return val ?? '—';
  };

  const handleExportExcel = () => {
    if (!rows) return;
    const data = rows.map((row) => {
      const obj = {};
      columns.forEach((col) => { obj[col.label] = formatCell(row, col); });
      return obj;
    });
    const worksheet = XLSX.utils.json_to_sheet(data);
    const workbook = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(workbook, worksheet, 'Report');
    XLSX.writeFile(workbook, `IES_Report_${Date.now()}.xlsx`);
  };

  const handleExportPdf = () => {
    if (!rows) return;
    const doc = new jsPDF({ orientation: 'landscape' });
    doc.setFontSize(14);
    doc.text('Integrated Eligibility System - Report', 14, 15);

    autoTable(doc, {
      startY: 22,
      head: [columns.map((c) => c.label)],
      body: rows.map((row) => columns.map((col) => String(formatCell(row, col)))),
      styles: { fontSize: 7 },
      headStyles: { fillColor: [24, 144, 255] },
    });

    doc.save(`IES_Report_${Date.now()}.pdf`);
  };

  return (
    <div className="rg-page">
      <div className="rg-header">
        <h1>Report Generation</h1>
        <p>Filter and export application data across the system.</p>
      </div>

      <form className="rg-filter-card" onSubmit={handleGenerate}>

        {/* Block 1 — Who */}
        <div className="rg-block">
          <div className="rg-block-title">1. Who</div>
          <div className="rg-block-grid">
            <div className="form-group">
              <label>Citizen (name, number, or ID)</label>
              <input
                type="text"
                name="citizenSearch"
                value={filter.citizenSearch}
                onChange={handleChange}
                placeholder="Leave blank for all citizens"
              />
            </div>
            <div className="form-group">
              <label>Applied By</label>
              <select name="appliedBy" value={filter.appliedBy} onChange={handleChange}>
                <option value="ALL">All</option>
                <option value="CITIZEN">Citizen (self)</option>
                <option value="CASE_WORKER">Case Worker</option>
              </select>
            </div>
          </div>
        </div>

        {/* Block 2 — What */}
        <div className="rg-block">
          <div className="rg-block-title">2. What</div>
          <div className="rg-block-grid">
            <div className="form-group">
              <label>Application Status</label>
              <select name="statusGroup" value={filter.statusGroup} onChange={handleChange}>
                <option value="ALL">All</option>
                <option value="APPROVED">Approved</option>
                <option value="REJECTED">Rejected</option>
                <option value="PENDING">Pending</option>
              </select>
            </div>
            <div className="form-group">
              <label>Plan</label>
              <select name="planId" value={filter.planId} onChange={handleChange}>
                <option value="">All Plans</option>
                {plans.map((p) => (
                  <option key={p.id} value={p.id}>{p.planName}</option>
                ))}
              </select>
            </div>
          </div>
        </div>

        {/* Block 3 — When */}
        <div className="rg-block">
          <div className="rg-block-title">3. When</div>
          <div className="rg-block-grid">
            <div className="form-group">
              <label>From Date</label>
              <input type="date" name="fromDate" value={filter.fromDate} onChange={handleChange} />
            </div>
            <div className="form-group">
              <label>To Date</label>
              <input type="date" name="toDate" value={filter.toDate} onChange={handleChange} />
            </div>
          </div>
        </div>

        {/* Block 4 — Report Scope */}
        <div className="rg-block">
          <div className="rg-block-title">4. Report Scope</div>
          <div className="rg-block-grid">
            <div className="form-group rg-scope-full">
              <label>Include</label>
              <select name="scope" value={filter.scope} onChange={handleChange}>
                <option value="SUMMARY">Application Summary</option>
                <option value="PAYMENT">+ Payment Transactions</option>
                <option value="ELIGIBILITY">+ Eligibility Result</option>
                <option value="BENEFIT">+ Benefit Disbursement</option>
                <option value="FULL">Full Report (everything)</option>
              </select>
            </div>
          </div>
        </div>

        <div className="rg-actions">
          <button type="button" className="rg-reset-btn" onClick={handleReset}>Reset</button>
          <button type="submit" className="rg-generate-btn" disabled={loading}>
            {loading ? 'Updating...' : 'Refresh Now'}
          </button>
        </div>
      </form>

      {loading && <div className="rg-live-indicator">Updating results...</div>}

      {error && <div className="rg-error">{error}</div>}

      {rows && (
        <div className="rg-results">
          <div className="rg-results-header">
            <h2>Results ({rows.length})</h2>
            {rows.length > 0 && (
              <div className="rg-export-buttons">
                <button className="rg-export-btn" onClick={handleExportExcel}>Download Excel</button>
                <button className="rg-export-btn rg-export-pdf" onClick={handleExportPdf}>Download PDF</button>
              </div>
            )}
          </div>

          <div className="rg-table-card">
            {rows.length === 0 ? (
              <div className="rg-empty">No applications match this filter.</div>
            ) : (
              <table className="rg-table">
                <thead>
                  <tr>
                    {columns.map((col) => <th key={col.key}>{col.label}</th>)}
                  </tr>
                </thead>
                <tbody>
                  {rows.map((row) => (
                    <tr key={row.id}>
                      {columns.map((col) => (
                        <td key={col.key}>
                          {col.key === 'status' ? <StatusBadge status={row.status} /> : formatCell(row, col)}
                        </td>
                      ))}
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        </div>
      )}
    </div>
  );
}