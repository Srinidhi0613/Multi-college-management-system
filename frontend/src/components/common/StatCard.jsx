import { classNames, formatNumber } from '../../utils/formatters';

export default function StatCard({ icon, label, value, iconBg = 'icon-bg-indigo', suffix = '', isNumeric = true }) {
  return (
    <div className="stat-card">
      <div className={classNames('stat-card-icon', iconBg)}>{icon}</div>
      <div className="stat-card-value">
        {isNumeric ? formatNumber(value) : value}
        {suffix}
      </div>
      <div className="stat-card-label">{label}</div>
    </div>
  );
}
