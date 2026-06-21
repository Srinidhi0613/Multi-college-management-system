import { useCallback, useState } from 'react';
import toast from 'react-hot-toast';
import { FiPlus, FiEdit2, FiTrash2 } from 'react-icons/fi';
import attendanceService from '../services/attendanceService';
import useFetch from '../hooks/useFetch';
import useColleges from '../hooks/useColleges';
import DataTable from '../components/tables/DataTable';
import StatusBadge from '../components/common/StatusBadge';
import CollegeSelector from '../components/common/CollegeSelector';
import Modal from '../components/common/Modal';
import ConfirmDialog from '../components/common/ConfirmDialog';
import AttendanceForm from '../components/forms/AttendanceForm';
import Loader from '../components/common/Loader';
import { formatDate } from '../utils/formatters';

const STATUS_OPTIONS = [
  { value: '', label: 'All Status' },
  { value: 'PRESENT', label: 'Present' },
  { value: 'ABSENT', label: 'Absent' },
  { value: 'LATE', label: 'Late' },
  { value: 'EXCUSED', label: 'Excused' },
];

export default function AttendancePage() {
  const { colleges, loading: collegesLoading } = useColleges();
  const [collegeId, setCollegeId] = useState('');
  const [status, setStatus] = useState('');
  const [page, setPage] = useState(0);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingRecord, setEditingRecord] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const [deleting, setDeleting] = useState(false);

  const effectiveCollegeId = collegeId || colleges[0]?.id || '';

  const fetcher = useCallback(() => {
    if (!effectiveCollegeId) return Promise.resolve({ data: { content: [] } });
    return attendanceService.getAll({ collegeId: effectiveCollegeId, status, page, size: 10, sortBy: 'attendanceDate', sortDir: 'desc' });
  }, [effectiveCollegeId, status, page]);

  const { data, loading, reload } = useFetch(fetcher, [effectiveCollegeId, status, page]);

  const openCreateModal = () => {
    setEditingRecord(null);
    setModalOpen(true);
  };

  const openEditModal = (record) => {
    setEditingRecord({ ...record, studentId: record.studentId, courseId: record.courseId });
    setModalOpen(true);
  };

  const handleSubmit = async (values) => {
    setSubmitting(true);
    try {
      if (editingRecord?.id) {
        await attendanceService.update(editingRecord.id, values);
        toast.success('Attendance updated successfully');
      } else {
        await attendanceService.create(values);
        toast.success('Attendance marked successfully');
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
      await attendanceService.remove(deleteTarget.id);
      toast.success('Attendance record deleted successfully');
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
    { key: 'attendanceDate', label: 'Date', render: (row) => formatDate(row.attendanceDate) },
    { key: 'status', label: 'Status', render: (row) => <StatusBadge status={row.status} /> },
    { key: 'remarks', label: 'Remarks', render: (row) => row.remarks || '—' },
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
          <h1 className="page-title">Attendance</h1>
          <p className="page-subtitle">Track and manage student attendance records.</p>
        </div>
        <button className="btn btn-primary" onClick={openCreateModal} disabled={!effectiveCollegeId}>
          <FiPlus /> Mark Attendance
        </button>
      </div>

      <DataTable
        columns={columns}
        rows={data?.content}
        loading={loading}
        pageData={data}
        onPageChange={setPage}
        emptyTitle="No attendance records found"
        emptySubtitle="Mark attendance for a student to get started."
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
        title={editingRecord?.id ? 'Edit Attendance' : 'Mark Attendance'}
        maxWidth="640px"
      >
        <AttendanceForm
          initialValues={editingRecord}
          collegeId={effectiveCollegeId}
          onSubmit={handleSubmit}
          onCancel={() => setModalOpen(false)}
          submitting={submitting}
        />
      </Modal>

      <ConfirmDialog
        isOpen={!!deleteTarget}
        title="Delete Attendance Record"
        message="Are you sure you want to delete this attendance record? This action cannot be undone."
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
        loading={deleting}
      />
    </div>
  );
}
