import { useCallback, useState } from 'react';
import toast from 'react-hot-toast';
import { FiPlus, FiEdit2, FiTrash2 } from 'react-icons/fi';
import departmentService from '../services/departmentService';
import collegeService from '../services/collegeService';
import useFetch from '../hooks/useFetch';
import useColleges from '../hooks/useColleges';
import DataTable from '../components/tables/DataTable';
import CollegeSelector from '../components/common/CollegeSelector';
import Modal from '../components/common/Modal';
import ConfirmDialog from '../components/common/ConfirmDialog';
import DepartmentForm from '../components/forms/DepartmentForm';
import EmptyState from '../components/common/EmptyState';
import Loader from '../components/common/Loader';
import { formatNumber } from '../utils/formatters';

export default function DepartmentsPage() {
  const { colleges, loading: collegesLoading } = useColleges();
  const [collegeId, setCollegeId] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [editingDept, setEditingDept] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const [deleting, setDeleting] = useState(false);

  const effectiveCollegeId = collegeId || colleges[0]?.id || '';

  const fetcher = useCallback(() => {
    if (!effectiveCollegeId) return Promise.resolve({ data: [] });
    return collegeService.getDepartments(effectiveCollegeId);
  }, [effectiveCollegeId]);

  const { data, loading, reload } = useFetch(fetcher, [effectiveCollegeId]);

  const openCreateModal = () => {
    setEditingDept({ collegeId: effectiveCollegeId });
    setModalOpen(true);
  };

  const openEditModal = (dept) => {
    setEditingDept({ ...dept, collegeId: dept.collegeId });
    setModalOpen(true);
  };

  const handleSubmit = async (values) => {
    setSubmitting(true);
    try {
      if (editingDept?.id) {
        await departmentService.update(editingDept.id, values);
        toast.success('Department updated successfully');
      } else {
        await departmentService.create(values);
        toast.success('Department created successfully');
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
      await departmentService.remove(deleteTarget.id);
      toast.success('Department deleted successfully');
      setDeleteTarget(null);
      reload();
    } catch {
      // handled globally
    } finally {
      setDeleting(false);
    }
  };

  if (collegesLoading) return <Loader fullPage label="Loading colleges…" />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Departments</h1>
          <p className="page-subtitle">Manage departments for a specific college.</p>
        </div>
        <button className="btn btn-primary" onClick={openCreateModal} disabled={!effectiveCollegeId}>
          <FiPlus /> Add Department
        </button>
      </div>

      <div className="table-wrapper">
        <div className="table-toolbar">
          <div className="table-toolbar-left">
            <CollegeSelector colleges={colleges} value={effectiveCollegeId} onChange={setCollegeId} allowAll={false} />
          </div>
        </div>

        {loading ? (
          <Loader label="Fetching departments…" />
        ) : !data || data.length === 0 ? (
          <EmptyState title="No departments found" subtitle="Add a department to this college to get started." />
        ) : (
          <div className="table-scroll">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Department</th>
                  <th>Code</th>
                  <th>HOD</th>
                  <th>Students</th>
                  <th>Faculty</th>
                  <th>Courses</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {data.map((dept) => (
                  <tr key={dept.id}>
                    <td className="fw-700">{dept.name}</td>
                    <td>{dept.departmentCode}</td>
                    <td>{dept.hodName || '—'}</td>
                    <td>{formatNumber(dept.studentCount)}</td>
                    <td>{formatNumber(dept.facultyCount)}</td>
                    <td>{formatNumber(dept.courseCount)}</td>
                    <td>
                      <div className="table-row-actions">
                        <button className="btn btn-ghost btn-icon btn-sm" onClick={() => openEditModal(dept)} title="Edit">
                          <FiEdit2 size={15} />
                        </button>
                        <button className="btn btn-ghost btn-icon btn-sm" onClick={() => setDeleteTarget(dept)} title="Delete">
                          <FiTrash2 size={15} color="var(--color-danger)" />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <Modal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        title={editingDept?.id ? 'Edit Department' : 'Add New Department'}
        maxWidth="640px"
      >
        <DepartmentForm
          initialValues={editingDept}
          colleges={colleges}
          onSubmit={handleSubmit}
          onCancel={() => setModalOpen(false)}
          submitting={submitting}
        />
      </Modal>

      <ConfirmDialog
        isOpen={!!deleteTarget}
        title="Delete Department"
        message={`Are you sure you want to delete "${deleteTarget?.name}"? This action cannot be undone.`}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
        loading={deleting}
      />
    </div>
  );
}
