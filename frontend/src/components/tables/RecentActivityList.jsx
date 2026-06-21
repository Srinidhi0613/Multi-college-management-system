import { FiUserPlus } from 'react-icons/fi';
import { timeAgo } from '../../utils/formatters';
import EmptyState from '../common/EmptyState';

export default function RecentActivityList({ activities = [] }) {
  if (!activities.length) {
    return <EmptyState title="No recent activity" subtitle="New admissions and updates will appear here." />;
  }

  return (
    <ul className="flex flex-col gap-16">
      {activities.map((activity, idx) => (
        <li key={idx} className="flex items-center gap-12">
          <div className="stat-card-icon icon-bg-indigo" style={{ width: 38, height: 38, fontSize: '1rem' }}>
            <FiUserPlus />
          </div>
          <div style={{ flex: 1, minWidth: 0 }}>
            <p className="fw-600" style={{ fontSize: '0.85rem' }}>
              {activity.description}: <span style={{ color: 'var(--color-primary)' }}>{activity.entityName}</span>
            </p>
            <p className="text-muted" style={{ fontSize: '0.76rem' }}>
              {activity.collegeName ? `${activity.collegeName} • ` : ''}
              {timeAgo(activity.timestamp)}
            </p>
          </div>
        </li>
      ))}
    </ul>
  );
}
