import { useCallback, useState } from 'react';
import toast from 'react-hot-toast';
import { FiPlus, FiEdit2, FiTrash2 } from 'react-icons/fi';
import studentService from '../services/studentService';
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
import StudentForm from '../components/forms/StudentForm';

const STATUS_OPTIONS = [
  { value: '', label: 'All Status' },
  { value: 'ACTIVE', label: 'Active' },
  { value: 'GRADUATED', label: 'Graduated' },
  { value: 'DROPPED', label: 'Dropped' },
  { value: 'SUSPENDED', label: 'Suspended' },
];

export default function StudentsPage() {
  const { colleges } = useColleges();
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState('');
  const [collegeId, setCollegeId] = useState('');
  const [page, setPage] = useState(0);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingStudent, setEditingStudent] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const [deleting, setDeleting] = useState(false);

  const debouncedSearch = useDebounce(search, 400);

  const fetcher = useCallback(() => {
    if (collegeId) {
      return collegeService.getStudents(collegeId, { search: debouncedSearch, status, page, size: 10 });
    }
    return studentService.getAll({ search: debouncedSearch, status, page, size: 10 });
  }, [debouncedSearch, status, collegeId, page]);

  const { data, loading, reload } = useFetch(fetcher, [debouncedSearch, status, collegeId, page]);

  const openCreateModal = () => {
    setEditingStudent(null);
    setModalOpen(true);
  };

  const openEditModal = (student) => {
    setEditingStudent({
      ...student,
      collegeId: student.collegeId,
      departmentId: student.departmentId,
    });
    setModalOpen(true);
  };

  const handleSubmit = async (values) => {
    setSubmitting(true);
    try {
      if (editingStudent) {
        await studentService.update(editingStudent.id, values);
        toast.success('Student updated successfully');
      } else {
        await studentService.create(values);
        toast.success('Student created successfully');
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
      await studentService.remove(deleteTarget.id);
      toast.success('Student deleted successfully');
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
      label: 'Student',
      render: (row) => (
        <div>
          <p className="fw-700" style={{ fontSize: '0.86rem' }}>{row.fullName}</p>
          <p className="text-muted" style={{ fontSize: '0.74rem' }}>{row.rollNumber}</p>
        </div>
      ),
    },
    { key: 'email', label: 'Email' },
    { key: 'collegeName', label: 'College' },
    { key: 'departmentName', label: 'Department' },
    { key: 'currentYear', label: 'Year', render: (row) => row.currentYear || '—' },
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
          <h1 className="page-title">Students</h1>
          <p className="page-subtitle">Manage student records across all colleges.</p>
        </div>
        <button className="btn btn-primary" onClick={openCreateModal}>
          <FiPlus /> Add Student
        </button>
      </div>

      <DataTable
        columns={columns}
        rows={data?.content}
        loading={loading}
        pageData={data}
        onPageChange={setPage}
        emptyTitle="No students found"
        emptySubtitle="Add a new student or adjust your filters."
        toolbar={
          <div className="table-toolbar-left">
            <SearchInput value={search} onChange={(v) => { setSearch(v); setPage(0); }} placeholder="Search students…" />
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
        title={editingStudent ? 'Edit Student' : 'Add New Student'}
        maxWidth="800px"
      >
        <StudentForm
          initialValues={editingStudent}
          colleges={colleges}
          onSubmit={handleSubmit}
          onCancel={() => setModalOpen(false)}
          submitting={submitting}
        />
      </Modal>

      <ConfirmDialog
        isOpen={!!deleteTarget}
        title="Delete Student"
        message={`Are you sure you want to delete "${deleteTarget?.fullName}"? This action cannot be undone.`}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
        loading={deleting}
      />
    </div>
  );
}
