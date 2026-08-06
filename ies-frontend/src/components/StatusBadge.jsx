import './StatusBadge.css';

// Maps backend status values to badge visual styles
const statusStyles = {
  ACTIVE: 'badge-approved',
  APPROVED: 'badge-approved',
  PAYMENT_DONE: 'badge-approved',
  BENEFIT_ISSUED: 'badge-approved',

  INACTIVE: 'badge-pending',
  PENDING: 'badge-pending',
  DRAFT: 'badge-pending',
  SUBMITTED: 'badge-pending',
  UNDER_REVIEW: 'badge-pending',
  ELIGIBILITY_CHECK: 'badge-pending',
  PAYMENT_PROCESSING: 'badge-pending',

  LOCKED: 'badge-denied',
  DENIED: 'badge-denied',
  REJECTED: 'badge-denied',
};

export default function StatusBadge({ status }) {
  const styleClass = statusStyles[status] || 'badge-pending';
  const label = status?.replace(/_/g, ' ');
  return <span className={`status-badge ${styleClass}`}>{label}</span>;
}