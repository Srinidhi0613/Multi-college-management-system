const STATUS_MAP = {
  ACTIVE: 'badge-success',
  INACTIVE: 'badge-neutral',
  GRADUATED: 'badge-info',
  DROPPED: 'badge-danger',
  SUSPENDED: 'badge-danger',
  ON_LEAVE: 'badge-warning',
  RESIGNED: 'badge-neutral',
  PRESENT: 'badge-success',
  ABSENT: 'badge-danger',
  LATE: 'badge-warning',
  EXCUSED: 'badge-info',
  PASS: 'badge-success',
  FAIL: 'badge-danger',
  WITHHELD: 'badge-warning',
};

export function getStatusBadgeClass(status) {
  return STATUS_MAP[status] || 'badge-neutral';
}
