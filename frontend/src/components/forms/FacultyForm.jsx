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
  { value: 'ON_LEAVE', label: 'On Leave' },
  { value: 'RESIGNED', label: 'Resigned' },
];

const DESIGNATION_OPTIONS = [
  { value: 'Professor', label: 'Professor' },
  { value: 'Associate Professor', label: 'Associate Professor' },
  { value: 'Assistant Professor', label: 'Assistant Professor' },
  { value: 'Lecturer', label: 'Lecturer' },
];

const EMPTY_FORM = {
  facultyCode: '',
  firstName: '',
  lastName: '',
  email: '',
  phone: '',
  designation: '',
  qualification: '',
  specialization: '',
  joiningDate: '',
  experienceYears: '',
  gender: 'OTHER',
  status: 'ACTIVE',
  salary: '',
  collegeId: '',
  departmentId: '',
};

export default function FacultyForm({ initialValues, colleges = [], onSubmit, onCancel, submitting }) {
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
      'facultyCode',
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
      experienceYears: values.experienceYears ? Number(values.experienceYears) : null,
      salary: values.salary ? Number(values.salary) : null,
    });
  };

  const collegeOptions = colleges.map((c) => ({ value: c.id, label: c.name }));
  const departmentOptions = departments.map((d) => ({ value: d.id, label: d.name }));

  return (
    <form id="faculty-form" onSubmit={handleSubmit}>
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
        <TextField label="Faculty Code" name="facultyCode" value={values.facultyCode} onChange={handleChange} error={errors.facultyCode} required placeholder="e.g. GIT-F001" />
        <TextField label="Email" name="email" type="email" value={values.email} onChange={handleChange} error={errors.email} required placeholder="faculty@college.edu" />
        <TextField label="First Name" name="firstName" value={values.firstName} onChange={handleChange} error={errors.firstName} required />
        <TextField label="Last Name" name="lastName" value={values.lastName} onChange={handleChange} error={errors.lastName} required />
        <TextField label="Phone" name="phone" value={values.phone} onChange={handleChange} placeholder="+91-9876500000" />
        <SelectField label="Designation" name="designation" value={values.designation} onChange={handleChange} options={DESIGNATION_OPTIONS} />
        <TextField label="Qualification" name="qualification" value={values.qualification} onChange={handleChange} placeholder="e.g. Ph.D Computer Science" />
        <TextField label="Specialization" name="specialization" value={values.specialization} onChange={handleChange} />
        <TextField label="Joining Date" name="joiningDate" type="date" value={values.joiningDate} onChange={handleChange} />
        <TextField label="Experience (Years)" name="experienceYears" type="number" value={values.experienceYears} onChange={handleChange} />
        <SelectField label="Gender" name="gender" value={values.gender} onChange={handleChange} options={GENDER_OPTIONS} />
        <SelectField label="Status" name="status" value={values.status} onChange={handleChange} options={STATUS_OPTIONS} />
        <TextField label="Salary" name="salary" type="number" value={values.salary} onChange={handleChange} />
      </div>

      <div className="modal-footer" style={{ padding: '20px 0 0', borderTop: 'none' }}>
        <button type="button" className="btn btn-secondary" onClick={onCancel} disabled={submitting}>
          Cancel
        </button>
        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? 'Saving…' : 'Save Faculty'}
        </button>
      </div>
    </form>
  );
}
