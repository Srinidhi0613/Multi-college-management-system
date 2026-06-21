import { useCallback, useState } from 'react';
import toast from 'react-hot-toast';
import { FiPlus, FiEdit2, FiTrash2 } from 'react-icons/fi';
import courseService from '../services/courseService';
import useFetch from '../hooks/useFetch';
import useDebounce from '../hooks/useDebounce';
import useColleges from '../hooks/useColleges';
import DataTable from '../components/tables/DataTable';
import SearchInput from '../components/common/SearchInput';
import StatusBadge from '../components/common/StatusBadge';
import CollegeSelector from '../components/common/CollegeSelector';
import Modal from '../components/common/Modal';
import ConfirmDialog from '../components/common/ConfirmDialog';
import CourseForm from '../components/forms/CourseForm';
import Loader from '../components/common/Loader';
import { formatNumber } from '../utils/formatters';

export default function CoursesPage() {
  const { colleges, loading: collegesLoading } = useColleges();
  const [collegeId, setCollegeId] = useState('');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingCourse, setEditingCourse] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const [deleting, setDeleting] = useState(false);

  const effectiveCollegeId = collegeId || colleges[0]?.id || '';
  const debouncedSearch = useDebounce(search, 400);

  const fetcher = useCallback(() => {
    if (!effectiveCollegeId) return Promise.resolve({ data: { content: [] } });
    return courseService.getAll({ collegeId: effectiveCollegeId, search: debouncedSearch, page, size: 10 });
  }, [effectiveCollegeId, debouncedSearch, page]);

  const { data, loading, reload } = useFetch(fetcher, [effectiveCollegeId, debouncedSearch, page]);

  const openCreateModal = () => {
    setEditingCourse({ collegeId: effectiveCollegeId });
    setModalOpen(true);
  };

  const openEditModal = (course) => {
    setEditingCourse({ ...course, collegeId: course.collegeId, departmentId: course.departmentId });
    setModalOpen(true);
  };

  const handleSubmit = async (values) => {
    setSubmitting(true);
    try {
      if (editingCourse?.id) {
        await courseService.update(editingCourse.id, values);
        toast.success('Course updated successfully');
      } else {
        await courseService.create(values);
        toast.success('Course created successfully');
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
      await courseService.remove(deleteTarget.id);
      toast.success('Course deleted successfully');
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
      key: 'courseName',
      label: 'Course',
      render: (row) => (
        <div>
          <p className="fw-700" style={{ fontSize: '0.86rem' }}>{row.courseName}</p>
          <p className="text-muted" style={{ fontSize: '0.74rem' }}>{row.courseCode}</p>
        </div>
      ),
    },
    { key: 'departmentName', label: 'Department' },
    { key: 'courseType', label: 'Type', render: (row) => <span className="badge badge-info">{row.courseType}</span> },
    { key: 'creditHours', label: 'Credits', render: (row) => row.creditHours || '—' },
    { key: 'semester', label: 'Semester' },
    { key: 'enrolledStudentCount', label: 'Enrolled', render: (row) => formatNumber(row.enrolledStudentCount) },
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
          <h1 className="page-title">Courses</h1>
          <p className="page-subtitle">Manage courses offered by a specific college.</p>
        </div>
        <button className="btn btn-primary" onClick={openCreateModal} disabled={!effectiveCollegeId}>
          <FiPlus /> Add Course
        </button>
      </div>

      <DataTable
        columns={columns}
        rows={data?.content}
        loading={loading}
        pageData={data}
        onPageChange={setPage}
        emptyTitle="No courses found"
        emptySubtitle="Add a course to this college to get started."
        toolbar={
          <div className="table-toolbar-left">
            <SearchInput value={search} onChange={(v) => { setSearch(v); setPage(0); }} placeholder="Search courses…" />
            <CollegeSelector colleges={colleges} value={effectiveCollegeId} onChange={(v) => { setCollegeId(v); setPage(0); }} allowAll={false} />
          </div>
        }
      />

      <Modal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        title={editingCourse?.id ? 'Edit Course' : 'Add New Course'}
        maxWidth="720px"
      >
        <CourseForm
          initialValues={editingCourse}
          colleges={colleges}
          onSubmit={handleSubmit}
          onCancel={() => setModalOpen(false)}
          submitting={submitting}
        />
      </Modal>

      <ConfirmDialog
        isOpen={!!deleteTarget}
        title="Delete Course"
        message={`Are you sure you want to delete "${deleteTarget?.courseName}"? This action cannot be undone.`}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
        loading={deleting}
      />
    </div>
  );
}
