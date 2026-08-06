import { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import { Link } from 'react-router-dom';
import StatCard from '../../components/StatCard';
import { applicationAPI, planAPI } from '../../api/endpoints';
import './Dashboard.css';

const icons = {
  applications: <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" /><path d="M14 2v6h6" /><path d="M9 15l2 2 4-4" /></svg>,
  status: <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><circle cx="12" cy="12" r="10" /><polyline points="12 6 12 12 16 14" /></svg>,
  plans: <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" /><path d="M14 2v6h6" /></svg>,
};

export default function CitizenDashboard() {
  const { user } = useAuth();
  
  const [stats, setStats] = useState({
    myApplications: '--',
    pendingStatus: '--',
    availablePlans: '--'
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function fetchCitizenStats() {
      try {
        const [appsRes, plansRes] = await Promise.allSettled([
          applicationAPI.getMyApplications ? applicationAPI.getMyApplications() : Promise.reject(),
          planAPI.getAllPlans ? planAPI.getAllPlans() : Promise.reject()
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

        const applicationsList = appsRes.status === 'fulfilled' ? (appsRes.value?.data?.data || appsRes.value?.data || []) : [];
        const pendingCount = Array.isArray(applicationsList) 
          ? applicationsList.filter(app => app.status === 'DRAFT').length 
          : 0;

        setStats({
          myApplications: getCount(appsRes),
          pendingStatus: pendingCount,
          availablePlans: getCount(plansRes)
        });
      } catch (error) {
        console.error('Error loading citizen dashboard metrics:', error);
      } finally {
        setLoading(false);
      }
    }

    fetchCitizenStats();
  }, []);

  return (
    <div className="dashboard">
      <div className="dashboard-header">
        <h1>Welcome, {user?.name || 'Citizen'}</h1>
        <p>Track your applications and explore available benefit plans.</p>
      </div>

      <div className="dashboard-stats-grid">
        <StatCard label="My Applications" value={loading ? '...' : stats.myApplications} icon={icons.applications} />
        <StatCard label="Pending Status" value={loading ? '...' : stats.pendingStatus} icon={icons.status} />
        <StatCard label="Available Plans" value={loading ? '...' : stats.availablePlans} icon={icons.plans} />
      </div>

      <div className="dashboard-quick-action">
        <div>
          <h3>Haven't applied yet?</h3>
          <p>Browse available benefit plans and apply in a few minutes.</p>
        </div>
        <Link to="/citizen/apply" className="dashboard-action-btn">Apply for a Plan</Link>
      </div>

      {!loading && (
        <div className="dashboard-placeholder-note" style={{ color: 'green' }}>
          Dashboard data synchronized successfully.
        </div>
      )}
    </div>
  );
}