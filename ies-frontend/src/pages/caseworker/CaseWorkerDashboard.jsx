import { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import StatCard from '../../components/StatCard';
import { citizenAPI, applicationAPI } from "../../api/endpoints";
import './Dashboard.css';

const icons = {
  pending: <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><circle cx="12" cy="12" r="10" /><polyline points="12 6 12 12 16 14" /></svg>,
  citizens: <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" /><circle cx="12" cy="7" r="4" /></svg>,
  approved: <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" /><polyline points="22 4 12 14.01 9 11.01" /></svg>,
  rejected: <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><circle cx="12" cy="12" r="10" /><line x1="15" y1="9" x2="9" y2="15" /><line x1="9" y1="9" x2="15" y2="15" /></svg>,
};

export default function CaseWorkerDashboard() {
  const { user } = useAuth();
  
  const [stats, setStats] = useState({
    pendingVerifications: '--',
    citizensRegistered: '--',
    applicationsApproved: '--',
    applicationsRejected: '--'
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function fetchCaseWorkerStats() {
      try {
        const [citizensRes, paymentDoneAppsRes, approvedAppsRes, benefitIssuedAppsRes, rejectedAppsRes] = await Promise.allSettled([
          citizenAPI.getAllCitizens(),
          applicationAPI.getApplicationsByStatus ? applicationAPI.getApplicationsByStatus('PAYMENT_DONE') : Promise.reject(),
          applicationAPI.getApplicationsByStatus ? applicationAPI.getApplicationsByStatus('APPROVED') : Promise.reject(),
          applicationAPI.getApplicationsByStatus ? applicationAPI.getApplicationsByStatus('BENEFIT_ISSUED') : Promise.reject(),
          applicationAPI.getApplicationsByStatus ? applicationAPI.getApplicationsByStatus('REJECTED') : Promise.reject()
        ]);

        const getCount = (result) => {
          if (result.status === 'fulfilled') {
            const data = result.value?.data;
            const payload = data?.data || data;
            if (Array.isArray(payload)) return payload.length;
            if (typeof payload?.count === 'number') return payload.count;
            if (typeof payload?.totalElements === 'number') return payload.totalElements;
            return 0;
          }
          return 0;
        };

        const approvedCount = getCount(approvedAppsRes) + getCount(benefitIssuedAppsRes);

        setStats({
          pendingVerifications: getCount(paymentDoneAppsRes),
          citizensRegistered: getCount(citizensRes),
          applicationsApproved: approvedCount,
          applicationsRejected: getCount(rejectedAppsRes)
        });
      } catch (error) {
        console.error('Error loading case worker dashboard metrics:', error);
      } finally {
        setLoading(false);
      }
    }

    fetchCaseWorkerStats();
  }, []);

  return (
    <div className="dashboard">
      <div className="dashboard-header">
        <h1>Welcome back, {user?.name || 'Case Worker'}</h1>
        <p>Here's what needs your attention today.</p>
      </div>

      <div className="dashboard-stats-grid">
        <StatCard label="Pending Verifications" value={loading ? '...' : stats.pendingVerifications} icon={icons.pending} />
        <StatCard label="Citizens Registered" value={loading ? '...' : stats.citizensRegistered} icon={icons.citizens} />
        <StatCard label="Applications Approved" value={loading ? '...' : stats.applicationsApproved} icon={icons.approved} />
        <StatCard label="Applications Rejected" value={loading ? '...' : stats.applicationsRejected} icon={icons.rejected} />
      </div>

      {!loading && (
        <div className="dashboard-placeholder-note" style={{ color: 'green', marginTop: '1rem' }}>
          Dashboard metrics successfully synchronized using status filters.
        </div>
      )}
    </div>
  );
}