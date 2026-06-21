import { useEffect, useState } from 'react';
import { TextField, SelectField, TextAreaField } from './FormFields';
import { validateRequired } from '../../utils/validation';
import collegeService from '../../services/collegeService';

const TYPE_OPTIONS = [
  { value: 'CORE', label: 'Core' },
  { value: 'ELECTIVE', label: 'Elective' },
  { value: 'LAB', label: 'Lab' },
];

const STATUS_OPTIONS = [
  { value: 'ACTIVE', label: 'Active' },
  { value: 'INACTIVE', label: 'Inactive' },
];

const EMPTY_FORM = {
  courseCode: '',
  courseName: '',
  creditHours: '',
  semester: '1',
  courseType: 'CORE',
  description: '',
  maxSeats: '',
  status: 'ACTIVE',
  collegeId: '',
  departmentId: '',
};

export default function CourseForm({ initialValues, colleges = [], onSubmit, onCancel, submitting }) {
  const [values, setValues] = useState({ ...EMPTY_FORM, ...initialValues });
  const [errors, setErrors] = useState({});
  const [departments, setDepartments] = useState([]);
  const [loadingDepartments, setLoadingDepartments] = useState(false);

  useEffect(() => {
    if (!values.collegeId) {
      setDepartments([]);
      return;
    }
    setLoadingDepartments(true);
    collegeService
      .getDepartments(values.collegeId)
      .then((res) => setDepartments(res.data || []))
      .catch(() => setDepartments([]))
      .finally(() => setLoadingDepartments(false));
  }, [values.collegeId]);

  const handleChange = (name, value) => {
    setValues((prev) => ({
      ...prev,
      [name]: value,
      ...(name === 'collegeId' ? { departmentId: '' } : {}),
    }));
    setErrors((prev) => ({ ...prev, [name]: undefined }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    const requiredErrors = validateRequired(values, ['courseCode', 'courseName', 'collegeId', 'departmentId']);
    if (Object.keys(requiredErrors).length > 0) {
      setErrors(requiredErrors);
      return;
    }
    onSubmit({
      ...values,
      collegeId: Number(values.collegeId),
      departmentId: Number(values.departmentId),
      creditHours: values.creditHours ? Number(values.creditHours) : null,
      maxSeats: values.maxSeats ? Number(values.maxSeats) : null,
    });
  };

  const collegeOptions = colleges.map((c) => ({ value: c.id, label: c.name }));
  const departmentOptions = departments.map((d) => ({ value: d.id, label: d.name }));

  return (
    <form id="course-form" onSubmit={handleSubmit}>
      <div className="form-grid">
        <SelectField label="College" name="collegeId" value={values.collegeId} onChange={handleChange} error={errors.collegeId} required options={collegeOptions} />
        <SelectField
          label="Department"
          name="departmentId"
          value={values.departmentId}
          onChange={handleChange}
          error={errors.departmentId}
          required
          options={departmentOptions}
          placeholder={loadingDepartments ? 'Loading…' : values.collegeId ? 'Select department' : 'Select a college first'}
        />
        <TextField label="Course Code" name="courseCode" value={values.courseCode} onChange={handleChange} error={errors.courseCode} required placeholder="e.g. CSE101" />
        <TextField label="Course Name" name="courseName" value={values.courseName} onChange={handleChange} error={errors.courseName} required placeholder="e.g. Data Structures & Algorithms" />
        <TextField label="Credit Hours" name="creditHours" type="number" value={values.creditHours} onChange={handleChange} />
        <TextField label="Semester" name="semester" value={values.semester} onChange={handleChange} placeholder="e.g. 3" />
        <SelectField label="Course Type" name="courseType" value={values.courseType} onChange={handleChange} options={TYPE_OPTIONS} />
        <TextField label="Max Seats" name="maxSeats" type="number" value={values.maxSeats} onChange={handleChange} />
        <SelectField label="Status" name="status" value={values.status} onChange={handleChange} options={STATUS_OPTIONS} />
        <TextAreaField label="Description" name="description" value={values.description} onChange={handleChange} fullWidth />
      </div>

      <div className="modal-footer" style={{ padding: '20px 0 0', borderTop: 'none' }}>
        <button type="button" className="btn btn-secondary" onClick={onCancel} disabled={submitting}>
          Cancel
        </button>
        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? 'Saving…' : 'Save Course'}
        </button>
      </div>
    </form>
  );
}
