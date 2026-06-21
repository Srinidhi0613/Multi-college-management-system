import Loader from '../common/Loader';
import EmptyState from '../common/EmptyState';
import Pagination from '../common/Pagination';

/**
 * Generic table shell. Pass `columns` (array of { key, label, render? }) and `rows`.
 * Pagination metadata follows the backend PagedResponse contract.
 */
export default function DataTable({
  columns,
  rows,
  loading,
  toolbar,
  pageData,
  onPageChange,
  emptyTitle,
  emptySubtitle,
  rowKey = 'id',
}) {
  return (
    <div className="table-wrapper">
      {toolbar && <div className="table-toolbar">{toolbar}</div>}

      {loading ? (
        <Loader label="Fetching records…" />
      ) : !rows || rows.length === 0 ? (
        <EmptyState title={emptyTitle} subtitle={emptySubtitle} />
      ) : (
        <div className="table-scroll">
          <table className="data-table">
            <thead>
              <tr>
                {columns.map((col) => (
                  <th key={col.key}>{col.label}</th>
                ))}
              </tr>
            </thead>
            <tbody>
              {rows.map((row) => (
                <tr key={row[rowKey]}>
                  {columns.map((col) => (
                    <td key={col.key}>{col.render ? col.render(row) : row[col.key]}</td>
                  ))}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {pageData && pageData.totalPages > 0 && !loading && (
        <Pagination
          pageNumber={pageData.pageNumber}
          totalPages={pageData.totalPages}
          totalElements={pageData.totalElements}
          pageSize={pageData.pageSize}
          onPageChange={onPageChange}
        />
      )}
    </div>
  );
}
