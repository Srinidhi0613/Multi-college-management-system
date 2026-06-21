import { useEffect, useState } from 'react';
import { TextField, SelectField } from './FormFields';
import { validateRequired } from '../../utils/validation';
import collegeService from '../../services/collegeService';

const STATUS_OPTIONS = [
  { value: 'PRESENT', label: 'Present' },
  { value: 'ABSENT', label: 'Absent' },
  { value: 'LATE', label: 'Late' },
  { value: 'EXCUSED', label: 'Excused' },
];

const EMPTY_FORM = {
  studentId: '',
  courseId: '',
  attendanceDate: '',
  status: 'PRESENT',
  remarks: '',
};

export default function AttendanceForm({ initialValues, collegeId, onSubmit, onCancel, submitting }) {
  const [values, setValues] = useState({ ...EMPTY_FORM, ...initialValues });
  const [errors, setErrors] = useState({});
  const [students, setStudents] = useState([]);
  const [courses, setCourses] = useState([]);

  useEffect(() => {
    if (!collegeId) return;
    collegeService.getStudents(collegeId, { size: 200 }).then((res) => setStudents(res.data?.content || []));
    collegeService.getCourses(collegeId).then((res) => setCourses(res.data || []));
  }, [collegeId]);

  const handleChange = (name, value) => {
    setValues((prev) => ({ ...prev, [name]: value }));
    setErrors((prev) => ({ ...prev, [name]: undefined }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    const requiredErrors = validateRequired(values, ['studentId', 'courseId', 'attendanceDate', 'status']);
    if (Object.keys(requiredErrors).length > 0) {
      setErrors(requiredErrors);
      return;
    }
    onSubmit({ ...values, studentId: Number(values.studentId), courseId: Number(values.courseId) });
  };

  const studentOptions = students.map((s) => ({ value: s.id, label: `${s.fullName} (${s.rollNumber})` }));
  const courseOptions = courses.map((c) => ({ value: c.id, label: `${c.courseName} (${c.courseCode})` }));

  return (
    <form id="attendance-form" onSubmit={handleSubmit}>
      <div className="form-grid">
        <SelectField label="Student" name="studentId" value={values.studentId} onChange={handleChange} error={errors.studentId} required options={studentOptions} fullWidth />
        <SelectField label="Course" name="courseId" value={values.courseId} onChange={handleChange} error={errors.courseId} required options={courseOptions} fullWidth />
        <TextField label="Date" name="attendanceDate" type="date" value={values.attendanceDate} onChange={handleChange} error={errors.attendanceDate} required />
        <SelectField label="Status" name="status" value={values.status} onChange={handleChange} error={errors.status} required options={STATUS_OPTIONS} />
        <TextField label="Remarks" name="remarks" value={values.remarks} onChange={handleChange} fullWidth placeholder="Optional note" />
      </div>

      <div className="modal-footer" style={{ padding: '20px 0 0', borderTop: 'none' }}>
        <button type="button" className="btn btn-secondary" onClick={onCancel} disabled={submitting}>
          Cancel
        </button>
        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? 'Saving…' : 'Save Attendance'}
        </button>
      </div>
    </form>
  );
}
