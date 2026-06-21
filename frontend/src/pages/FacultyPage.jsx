import { useCallback, useState } from 'react';
import toast from 'react-hot-toast';
import { FiPlus, FiEdit2, FiTrash2 } from 'react-icons/fi';
import facultyService from '../services/facultyService';
import collegeService from '../services/collegeService';
import useFetch from '../hooks/useFetch';
import useDebounce from '../hooks/useDebounce';
import useColleges from '../hooks/useColleges';
import DataTable from '../components/tables/DataTable';
import SearchInput from '../components/common/SearchInput';
import StatusBadge from '../components/common/StatusBadge';
import CollegeSelector from '../components/common/CollegeSelector';
import Modal from '../components/common/Modal';
import ConfirmDialog from '../components/common/ConfirmDialog';
import FacultyForm from '../components/forms/FacultyForm';

const STATUS_OPTIONS = [
  { value: '', label: 'All Status' },
  { value: 'ACTIVE', label: 'Active' },
  { value: 'ON_LEAVE', label: 'On Leave' },
  { value: 'RESIGNED', label: 'Resigned' },
];

export default function FacultyPage() {
  const { colleges } = useColleges();
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState('');
  const [collegeId, setCollegeId] = useState('');
  const [page, setPage] = useState(0);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingFaculty, setEditingFaculty] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const [deleting, setDeleting] = useState(false);

  const debouncedSearch = useDebounce(search, 400);

  const fetcher = useCallback(() => {
    if (collegeId) {
      return collegeService.getFaculty(collegeId, { search: debouncedSearch, status, page, size: 10 });
    }
    return facultyService.getAll({ search: debouncedSearch, status, page, size: 10 });
  }, [debouncedSearch, status, collegeId, page]);

  const { data, loading, reload } = useFetch(fetcher, [debouncedSearch, status, collegeId, page]);

  const openCreateModal = () => {
    setEditingFaculty(null);
    setModalOpen(true);
  };

  const openEditModal = (faculty) => {
    setEditingFaculty({ ...faculty, collegeId: faculty.collegeId, departmentId: faculty.departmentId });
    setModalOpen(true);
  };

  const handleSubmit = async (values) => {
    setSubmitting(true);
    try {
      if (editingFaculty) {
        await facultyService.update(editingFaculty.id, values);
        toast.success('Faculty member updated successfully');
      } else {
        await facultyService.create(values);
        toast.success('Faculty member created successfully');
      }
      setModalOpen(false);
      reload();
    } catch {
      // handled globally
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await facultyService.remove(deleteTarget.id);
      toast.success('Faculty member deleted successfully');
      setDeleteTarget(null);
      reload();
    } catch {
      // handled globally
    } finally {
      setDeleting(false);
    }
  };

  const columns = [
    {
      key: 'fullName',
      label: 'Faculty',
      render: (row) => (
        <div>
          <p className="fw-700" style={{ fontSize: '0.86rem' }}>{row.fullName}</p>
          <p className="text-muted" style={{ fontSize: '0.74rem' }}>{row.facultyCode}</p>
        </div>
      ),
    },
    { key: 'designation', label: 'Designation', render: (row) => row.designation || '—' },
    { key: 'collegeName', label: 'College' },
    { key: 'departmentName', label: 'Department' },
    { key: 'experienceYears', label: 'Experience', render: (row) => (row.experienceYears ? `${row.experienceYears} yrs` : '—') },
    { key: 'status', label: 'Status', render: (row) => <StatusBadge status={row.status} /> },
    {
      key: 'actions',
      label: '',
      render: (row) => (
        <div className="table-row-actions">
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
          <h1 className="page-title">Faculty</h1>
          <p className="page-subtitle">Manage faculty members across all colleges.</p>
        </div>
        <button className="btn btn-primary" onClick={openCreateModal}>
          <FiPlus /> Add Faculty
        </button>
      </div>

      <DataTable
        columns={columns}
        rows={data?.content}
        loading={loading}
        pageData={data}
        onPageChange={setPage}
        emptyTitle="No faculty members found"
        emptySubtitle="Add a new faculty member or adjust your filters."
        toolbar={
          <div className="table-toolbar-left">
            <SearchInput value={search} onChange={(v) => { setSearch(v); setPage(0); }} placeholder="Search faculty…" />
            <CollegeSelector colleges={colleges} value={collegeId} onChange={(v) => { setCollegeId(v); setPage(0); }} />
            <select className="filter-select" value={status} onChange={(e) => { setStatus(e.target.value); setPage(0); }}>
              {STATUS_OPTIONS.map((opt) => (
                <option key={opt.value} value={opt.value}>{opt.label}</option>
              ))}
            </select>
          </div>
        }
      />

      <Modal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        title={editingFaculty ? 'Edit Faculty Member' : 'Add New Faculty Member'}
        maxWidth="800px"
      >
        <FacultyForm
          initialValues={editingFaculty}
          colleges={colleges}
          onSubmit={handleSubmit}
          onCancel={() => setModalOpen(false)}
          submitting={submitting}
        />
      </Modal>

      <ConfirmDialog
        isOpen={!!deleteTarget}
        title="Delete Faculty Member"
        message={`Are you sure you want to delete "${deleteTarget?.fullName}"? This action cannot be undone.`}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
        loading={deleting}
      />
    </div>
  );
}
