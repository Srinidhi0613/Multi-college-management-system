import { useCallback, useState } from 'react';
import { Link } from 'react-router-dom';
import toast from 'react-hot-toast';
import { FiPlus, FiEdit2, FiTrash2, FiEye, FiBookOpen } from 'react-icons/fi';
import collegeService from '../services/collegeService';
import useFetch from '../hooks/useFetch';
import useDebounce from '../hooks/useDebounce';
import DataTable from '../components/tables/DataTable';
import SearchInput from '../components/common/SearchInput';
import StatusBadge from '../components/common/StatusBadge';
import Modal from '../components/common/Modal';
import ConfirmDialog from '../components/common/ConfirmDialog';
import CollegeForm from '../components/forms/CollegeForm';
import { formatNumber } from '../utils/formatters';

const STATUS_OPTIONS = [
  { value: '', label: 'All Status' },
  { value: 'ACTIVE', label: 'Active' },
  { value: 'INACTIVE', label: 'Inactive' },
];

export default function CollegesPage() {
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState('');
  const [page, setPage] = useState(0);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingCollege, setEditingCollege] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const [deleting, setDeleting] = useState(false);

  const debouncedSearch = useDebounce(search, 400);

  const fetcher = useCallback(
    () => collegeService.getAll({ search: debouncedSearch, status, page, size: 10, sortBy: 'name', sortDir: 'asc' }),
    [debouncedSearch, status, page]
  );
  const { data, loading, reload } = useFetch(fetcher, [debouncedSearch, status, page]);

  const openCreateModal = () => {
    setEditingCollege(null);
    setModalOpen(true);
  };

  const openEditModal = (college) => {
    setEditingCollege(college);
    setModalOpen(true);
  };

  const handleSubmit = async (values) => {
    setSubmitting(true);
    try {
      if (editingCollege) {
        await collegeService.update(editingCollege.id, values);
        toast.success('College updated successfully');
      } else {
        await collegeService.create(values);
        toast.success('College created successfully');
      }
      setModalOpen(false);
      reload();
    } catch {
      // error toast handled globally
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await collegeService.remove(deleteTarget.id);
      toast.success('College deleted successfully');
      setDeleteTarget(null);
      reload();
    } catch {
      // error toast handled globally
    } finally {
      setDeleting(false);
    }
  };

  const columns = [
    {
      key: 'name',
      label: 'College',
      render: (row) => (
        <div>
          <p className="fw-700" style={{ fontSize: '0.86rem' }}>{row.name}</p>
          <p className="text-muted" style={{ fontSize: '0.74rem' }}>{row.collegeCode}</p>
        </div>
      ),
    },
    { key: 'city', label: 'Location', render: (row) => `${row.city || '—'}, ${row.state || ''}` },
    { key: 'studentCount', label: 'Students', render: (row) => formatNumber(row.studentCount) },
    { key: 'facultyCount', label: 'Faculty', render: (row) => formatNumber(row.facultyCount) },
    { key: 'departmentCount', label: 'Departments', render: (row) => formatNumber(row.departmentCount) },
    { key: 'status', label: 'Status', render: (row) => <StatusBadge status={row.status} /> },
    {
      key: 'actions',
      label: '',
      render: (row) => (
        <div className="table-row-actions">
          <Link to={`/colleges/${row.id}`} className="btn btn-ghost btn-icon btn-sm" title="View details">
            <FiEye size={15} />
          </Link>
          <button className="btn btn-ghost btn-icon btn-sm" onClick={() => openEditModal(row)} title="Edit">
            <FiEdit2 size={15} />
          </button>
          <button className="btn btn-ghost btn-icon btn-sm" onClick={() => setDeleteTarget(row)} title="Delete">
            <FiTrash2 size={15} color="var(--color-danger)" />
          </button>
        </div>
      ),
    },
  ];

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Colleges</h1>
          <p className="page-subtitle">Manage all institutions in the centralized system.</p>
        </div>
        <button className="btn btn-primary" onClick={openCreateModal}>
          <FiPlus /> Add College
        </button>
      </div>

      <DataTable
        columns={columns}
        rows={data?.content}
        loading={loading}
        pageData={data}
        onPageChange={setPage}
        emptyTitle="No colleges found"
        emptySubtitle="Add your first college to get started."
        toolbar={
          <>
            <div className="table-toolbar-left">
              <SearchInput value={search} onChange={(v) => { setSearch(v); setPage(0); }} placeholder="Search colleges…" />
              <select className="filter-select" value={status} onChange={(e) => { setStatus(e.target.value); setPage(0); }}>
                {STATUS_OPTIONS.map((opt) => (
                  <option key={opt.value} value={opt.value}>{opt.label}</option>
                ))}
              </select>
            </div>
          </>
        }
      />

      <Modal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        title={editingCollege ? 'Edit College' : 'Add New College'}
        maxWidth="760px"
      >
        <CollegeForm
          initialValues={editingCollege}
          onSubmit={handleSubmit}
          onCancel={() => setModalOpen(false)}
          submitting={submitting}
        />
      </Modal>

      <ConfirmDialog
        isOpen={!!deleteTarget}
        title="Delete College"
        message={`Are you sure you want to delete "${deleteTarget?.name}"? This action cannot be undone.`}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
        loading={deleting}
      />
    </div>
  );
}
