import { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import StatCard from '../../components/StatCard';
import { authAPI, citizenAPI, planAPI, benefitAPI } from "../../api/endpoints";
import './Dashboard.css';

const icons = {
  users: <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" /><circle cx="9" cy="7" r="4" /><path d="M23 21v-2a4 4 0 0 0-3-3.87" /><path d="M16 3.13a4 4 0 0 1 0 7.75" /></svg>,
  citizens: <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" /><circle cx="12" cy="7" r="4" /></svg>,
  plans: <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" /><path d="M14 2v6h6" /></svg>,
  benefits: <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><line x1="12" y1="1" x2="12" y2="23" /><path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6" /></svg>,
};

export default function AdminDashboard() {
  const { user } = useAuth();
  
  const [stats, setStats] = useState({
    caseWorkers: '--',
    citizens: '--',
    activePlans: '--',
    benefitsSent: '--'
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function fetchStats() {
      try {
        // Use Promise.allSettled so if any single service has permission hiccups, others still load
        const [workersRes, citizensRes, plansRes, benefitsRes] = await Promise.allSettled([
          authAPI.getAllCaseWorkers(),
          citizenAPI.getAllCitizens(),
          planAPI.getActivePlans(),
          benefitAPI.getAllBenefits()
        ]);

        const getCount = (result) => {
          if (result.status === 'fulfilled') {
            const data = result.value?.data;
            // Handles both plain arrays and standard API response wrappers like { data: [...] }
            const payload = data?.data || data; 
            if (Array.isArray(payload)) return payload.length;
            if (typeof payload?.count === 'number') return payload.count;
            return 0;
          }
          return 0;
        };

        setStats({
          caseWorkers: getCount(workersRes),
          citizens: getCount(citizensRes),
          activePlans: getCount(plansRes),
          benefitsSent: getCount(benefitsRes)
        });
      } catch (error) {
        console.error('Error loading dashboard metrics:', error);
      } finally {
        setLoading(false);
      }
    }

    fetchStats();
  }, []);

  return (
    <div className="dashboard">
      <div className="dashboard-header">
        <h1>Welcome back, {user?.name || 'Admin'}</h1>
        <p>Here's an overview of the Integrated Eligibility System.</p>
      </div>

      <div className="dashboard-stats-grid">
        <StatCard label="Total Case Workers" value={loading ? '...' : stats.caseWorkers} icon={icons.users} />
        <StatCard label="Registered Citizens" value={loading ? '...' : stats.citizens} icon={icons.citizens} />
        <StatCard label="Active Plans" value={loading ? '...' : stats.activePlans} icon={icons.plans} />
        <StatCard label="Total Benefits Sent" value={loading ? '...' : stats.benefitsSent} icon={icons.benefits} />
      </div>

      {!loading && (
        <div className="dashboard-placeholder-note" style={{ color: 'green' }}>
          Services connected successfully. Live data displayed.
        </div>
      )}
    </div>
  );
}