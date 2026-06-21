import { FiInbox } from 'react-icons/fi';

export default function EmptyState({ icon, title = 'No records found', subtitle = 'Try adjusting your filters or add a new record.' }) {
  return (
    <div className="table-empty-state">
      {icon || <FiInbox size={36} />}
      <p className="fw-700" style={{ color: 'var(--text-primary)' }}>{title}</p>
      <p style={{ fontSize: '0.84rem' }}>{subtitle}</p>
    </div>
  );
}
