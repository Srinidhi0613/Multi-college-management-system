import { getStatusBadgeClass } from '../../utils/statusBadge';
import { classNames } from '../../utils/formatters';

export default function StatusBadge({ status }) {
  if (!status) return <span className="badge badge-neutral">—</span>;
  return (
    <span className={classNames('badge', getStatusBadgeClass(status))}>
      {status.replace(/_/g, ' ')}
    </span>
  );
}
