import './StatCard.css';

export default function StatCard({ label, value, icon, accentColor }) {
  return (
    <div className="stat-card">
      <div className="stat-card-icon" style={{ background: accentColor || 'var(--accent-blue-light)' }}>
        {icon}
      </div>
      <div className="stat-card-info">
        <span className="stat-card-value">{value}</span>
        <span className="stat-card-label">{label}</span>
      </div>
    </div>
  );
}