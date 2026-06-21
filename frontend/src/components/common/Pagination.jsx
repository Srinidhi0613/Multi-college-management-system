import { FiChevronLeft, FiChevronRight } from 'react-icons/fi';

export default function Pagination({ pageNumber, totalPages, totalElements, pageSize, onPageChange }) {
  if (totalPages <= 0) return null;

  const visiblePages = [];
  const windowSize = 5;
  let start = Math.max(0, pageNumber - Math.floor(windowSize / 2));
  let end = Math.min(totalPages - 1, start + windowSize - 1);
  start = Math.max(0, end - windowSize + 1);

  for (let i = start; i <= end; i += 1) {
    visiblePages.push(i);
  }

  const from = totalElements === 0 ? 0 : pageNumber * pageSize + 1;
  const to = Math.min(totalElements, (pageNumber + 1) * pageSize);

  return (
    <div className="table-pagination">
      <span className="text-muted" style={{ fontSize: '0.82rem' }}>
        Showing <strong style={{ color: 'var(--text-primary)' }}>{from}-{to}</strong> of{' '}
        <strong style={{ color: 'var(--text-primary)' }}>{totalElements}</strong> results
      </span>
      <div className="pagination-controls">
        <button
          className="pagination-btn"
          onClick={() => onPageChange(pageNumber - 1)}
          disabled={pageNumber === 0}
          aria-label="Previous page"
        >
          <FiChevronLeft size={16} />
        </button>
        {start > 0 && <span className="text-muted">…</span>}
        {visiblePages.map((p) => (
          <button
            key={p}
            className={`pagination-btn ${p === pageNumber ? 'active' : ''}`}
            onClick={() => onPageChange(p)}
          >
            {p + 1}
          </button>
        ))}
        {end < totalPages - 1 && <span className="text-muted">…</span>}
        <button
          className="pagination-btn"
          onClick={() => onPageChange(pageNumber + 1)}
          disabled={pageNumber >= totalPages - 1}
          aria-label="Next page"
        >
          <FiChevronRight size={16} />
        </button>
      </div>
    </div>
  );
}
