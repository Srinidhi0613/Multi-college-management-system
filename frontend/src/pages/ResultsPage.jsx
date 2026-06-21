import { useCallback, useState } from 'react';
import toast from 'react-hot-toast';
import { FiPlus, FiEdit2, FiTrash2 } from 'react-icons/fi';
import resultService from '../services/resultService';
import useFetch from '../hooks/useFetch';
import useColleges from '../hooks/useColleges';
import DataTable from '../components/tables/DataTable';
import StatusBadge from '../components/common/StatusBadge';
import CollegeSelector from '../components/common/CollegeSelector';
import Modal from '../components/common/Modal';
import ConfirmDialog from '../components/common/ConfirmDialog';
import ResultForm from '../components/forms/ResultForm';
import Loader from '../components/common/Loader';

const STATUS_OPTIONS = [
  { value: '', label: 'All Status' },
  { value: 'PASS', label: 'Pass' },
  { value: 'FAIL', label: 'Fail' },
  { value: 'WITHHELD', label: 'Withheld' },
];

export default function ResultsPage() {
  const { colleges, loading: collegesLoading } = useColleges();
  const [collegeId, setCollegeId] = useState('');
  const [status, setStatus] = useState('');
  const [page, setPage] = useState(0);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingResult, setEditingResult] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const [deleting, setDeleting] = useState(false);

  const effectiveCollegeId = collegeId || colleges[0]?.id || '';

  const fetcher = useCallback(() => {
    if (!effectiveCollegeId) return Promise.resolve({ data: { content: [] } });
    return resultService.getAll({ collegeId: effectiveCollegeId, status, page, size: 10 });
  }, [effectiveCollegeId, status, page]);

  const { data, loading, reload } = useFetch(fetcher, [effectiveCollegeId, status, page]);

  const openCreateModal = () => {
    setEditingResult(null);
    setModalOpen(true);
  };

  const openEditModal = (result) => {
    setEditingResult({ ...result, studentId: result.studentId, courseId: result.courseId });
    setModalOpen(true);
  };

  const handleSubmit = async (values) => {
    setSubmitting(true);
    try {
      if (editingResult?.id) {
        await resultService.update(editingResult.id, values);
        toast.success('Result updated successfully');
      } else {
        await resultService.create(values);
        toast.success('Result created successfully');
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
      await resultService.remove(deleteTarget.id);
      toast.success('Result deleted successfully');
      setDeleteTarget(null);
      reload();
    } catch {
      // handled globally
    } finally {
      setDeleting(false);
    }
  };

  const columns = [
    { key: 'studentName', label: 'Student', render: (row) => (
        <div>
          <p className="fw-700" style={{ fontSize: '0.86rem' }}>{row.studentName}</p>
          <p className="text-muted" style={{ fontSize: '0.74rem' }}>{row.studentRollNumber}</p>
        </div>
    ) },
    { key: 'courseName', label: 'Course' },
    { key: 'semester', label: 'Semester' },
    { key: 'marksObtained', label: 'Marks', render: (row) => `${row.marksObtained ?? '—'} / ${row.maxMarks}` },
    { key: 'grade', label: 'Grade', render: (row) => <span className="badge badge-info">{row.grade || '—'}</span> },
    { key: 'gradePoint', label: 'GP', render: (row) => row.gradePoint ?? '—' },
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

  if (collegesLoading) return <Loader fullPage label="Loading colleges…" />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Results</h1>
          <p className="page-subtitle">Track and manage student academic performance.</p>
        </div>
        <button className="btn btn-primary" onClick={openCreateModal} disabled={!effectiveCollegeId}>
          <FiPlus /> Add Result
        </button>
      </div>

      <DataTable
        columns={columns}
        rows={data?.content}
        loading={loading}
        pageData={data}
        onPageChange={setPage}
        emptyTitle="No results found"
        emptySubtitle="Add a result for a student to get started."
        toolbar={
          <div className="table-toolbar-left">
            <CollegeSelector colleges={colleges} value={effectiveCollegeId} onChange={(v) => { setCollegeId(v); setPage(0); }} allowAll={false} />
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
        title={editingResult?.id ? 'Edit Result' : 'Add New Result'}
        maxWidth="640px"
      >
        <ResultForm
          initialValues={editingResult}
          collegeId={effectiveCollegeId}
          onSubmit={handleSubmit}
          onCancel={() => setModalOpen(false)}
          submitting={submitting}
        />
      </Modal>

      <ConfirmDialog
        isOpen={!!deleteTarget}
        title="Delete Result"
        message="Are you sure you want to delete this result record? This action cannot be undone."
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
        loading={deleting}
      />
    </div>
  );
}
