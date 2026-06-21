import { useState } from 'react';
import { TextField, SelectField, TextAreaField } from './FormFields';
import { validateRequired } from '../../utils/validation';

const EMPTY_FORM = {
  departmentCode: '',
  name: '',
  hodName: '',
  description: '',
  establishedYear: '',
  collegeId: '',
};

export default function DepartmentForm({ initialValues, colleges = [], onSubmit, onCancel, submitting, lockCollege = false }) {
  const [values, setValues] = useState({ ...EMPTY_FORM, ...initialValues });
  const [errors, setErrors] = useState({});

  const handleChange = (name, value) => {
    setValues((prev) => ({ ...prev, [name]: value }));
    setErrors((prev) => ({ ...prev, [name]: undefined }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    const requiredErrors = validateRequired(values, ['departmentCode', 'name', 'collegeId']);
    if (Object.keys(requiredErrors).length > 0) {
      setErrors(requiredErrors);
      return;
    }
    onSubmit({ ...values, collegeId: Number(values.collegeId), establishedYear: values.establishedYear ? Number(values.establishedYear) : null });
  };

  const collegeOptions = colleges.map((c) => ({ value: c.id, label: c.name }));

  return (
    <form id="department-form" onSubmit={handleSubmit}>
      <div className="form-grid">
        <SelectField
          label="College"
          name="collegeId"
          value={values.collegeId}
          onChange={handleChange}
          error={errors.collegeId}
          required
          options={collegeOptions}
          fullWidth
        />
        <TextField label="Department Code" name="departmentCode" value={values.departmentCode} onChange={handleChange} error={errors.departmentCode} required placeholder="e.g. CSE" />
        <TextField label="Department Name" name="name" value={values.name} onChange={handleChange} error={errors.name} required placeholder="e.g. Computer Science & Engineering" />
        <TextField label="Head of Department" name="hodName" value={values.hodName} onChange={handleChange} placeholder="e.g. Dr. Neha Sharma" />
        <TextField label="Established Year" name="establishedYear" type="number" value={values.establishedYear} onChange={handleChange} placeholder="e.g. 1999" />
        <TextAreaField label="Description" name="description" value={values.description} onChange={handleChange} fullWidth />
      </div>

      <div className="modal-footer" style={{ padding: '20px 0 0', borderTop: 'none' }}>
        <button type="button" className="btn btn-secondary" onClick={onCancel} disabled={submitting}>
          Cancel
        </button>
        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? 'Saving…' : 'Save Department'}
        </button>
      </div>
    </form>
  );
}
