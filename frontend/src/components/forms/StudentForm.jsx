import { useEffect, useState } from 'react';
import { TextField, SelectField } from './FormFields';
import { validateRequired, validateEmail } from '../../utils/validation';
import collegeService from '../../services/collegeService';

const GENDER_OPTIONS = [
  { value: 'MALE', label: 'Male' },
  { value: 'FEMALE', label: 'Female' },
  { value: 'OTHER', label: 'Other' },
];

const STATUS_OPTIONS = [
  { value: 'ACTIVE', label: 'Active' },
  { value: 'GRADUATED', label: 'Graduated' },
  { value: 'DROPPED', label: 'Dropped' },
  { value: 'SUSPENDED', label: 'Suspended' },
];

const EMPTY_FORM = {
  rollNumber: '',
  firstName: '',
  lastName: '',
  email: '',
  phone: '',
  dateOfBirth: '',
  gender: 'OTHER',
  address: '',
  admissionDate: '',
  currentSemester: '',
  currentYear: '',
  status: 'ACTIVE',
  guardianName: '',
  guardianPhone: '',
  collegeId: '',
  departmentId: '',
};

export default function StudentForm({ initialValues, colleges = [], onSubmit, onCancel, submitting }) {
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
    const requiredErrors = validateRequired(values, [
      'rollNumber',
      'firstName',
      'lastName',
      'email',
      'collegeId',
      'departmentId',
    ]);
    const emailError = validateEmail(values.email);
    const allErrors = { ...requiredErrors };
    if (emailError) allErrors.email = emailError;

    if (Object.keys(allErrors).length > 0) {
      setErrors(allErrors);
      return;
    }

    onSubmit({
      ...values,
      collegeId: Number(values.collegeId),
      departmentId: Number(values.departmentId),
      currentSemester: values.currentSemester ? Number(values.currentSemester) : null,
      currentYear: values.currentYear ? Number(values.currentYear) : null,
    });
  };

  const collegeOptions = colleges.map((c) => ({ value: c.id, label: c.name }));
  const departmentOptions = departments.map((d) => ({ value: d.id, label: d.name }));

  return (
    <form id="student-form" onSubmit={handleSubmit}>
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
        <TextField label="Roll Number" name="rollNumber" value={values.rollNumber} onChange={handleChange} error={errors.rollNumber} required placeholder="e.g. GIT-CSE-2023-001" />
        <TextField label="Email" name="email" type="email" value={values.email} onChange={handleChange} error={errors.email} required placeholder="student@college.edu" />
        <TextField label="First Name" name="firstName" value={values.firstName} onChange={handleChange} error={errors.firstName} required />
        <TextField label="Last Name" name="lastName" value={values.lastName} onChange={handleChange} error={errors.lastName} required />
        <TextField label="Phone" name="phone" value={values.phone} onChange={handleChange} placeholder="+91-9000000000" />
        <SelectField label="Gender" name="gender" value={values.gender} onChange={handleChange} options={GENDER_OPTIONS} />
        <TextField label="Date of Birth" name="dateOfBirth" type="date" value={values.dateOfBirth} onChange={handleChange} />
        <TextField label="Admission Date" name="admissionDate" type="date" value={values.admissionDate} onChange={handleChange} />
        <TextField label="Current Semester" name="currentSemester" type="number" value={values.currentSemester} onChange={handleChange} placeholder="e.g. 3" />
        <TextField label="Current Year" name="currentYear" type="number" value={values.currentYear} onChange={handleChange} placeholder="e.g. 2" />
        <SelectField label="Status" name="status" value={values.status} onChange={handleChange} options={STATUS_OPTIONS} />
        <TextField label="Guardian Name" name="guardianName" value={values.guardianName} onChange={handleChange} />
        <TextField label="Guardian Phone" name="guardianPhone" value={values.guardianPhone} onChange={handleChange} />
        <TextField label="Address" name="address" value={values.address} onChange={handleChange} fullWidth />
      </div>

      <div className="modal-footer" style={{ padding: '20px 0 0', borderTop: 'none' }}>
        <button type="button" className="btn btn-secondary" onClick={onCancel} disabled={submitting}>
          Cancel
        </button>
        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? 'Saving…' : 'Save Student'}
        </button>
      </div>
    </form>
  );
}
