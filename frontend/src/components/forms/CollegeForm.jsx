import { useState } from 'react';
import { TextField, SelectField } from './FormFields';
import { validateRequired, validateEmail } from '../../utils/validation';

const STATUS_OPTIONS = [
  { value: 'ACTIVE', label: 'Active' },
  { value: 'INACTIVE', label: 'Inactive' },
];

const EMPTY_FORM = {
  collegeCode: '',
  name: '',
  address: '',
  city: '',
  state: '',
  pincode: '',
  country: '',
  email: '',
  phone: '',
  website: '',
  establishedDate: '',
  principalName: '',
  status: 'ACTIVE',
  accreditation: '',
};

export default function CollegeForm({ initialValues, onSubmit, onCancel, submitting }) {
  const [values, setValues] = useState({ ...EMPTY_FORM, ...initialValues });
  const [errors, setErrors] = useState({});

  const handleChange = (name, value) => {
    setValues((prev) => ({ ...prev, [name]: value }));
    setErrors((prev) => ({ ...prev, [name]: undefined }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    const requiredErrors = validateRequired(values, ['collegeCode', 'name']);
    const emailError = validateEmail(values.email);
    const allErrors = { ...requiredErrors };
    if (emailError) allErrors.email = emailError;

    if (Object.keys(allErrors).length > 0) {
      setErrors(allErrors);
      return;
    }
    onSubmit(values);
  };

  return (
    <form id="college-form" onSubmit={handleSubmit}>
      <div className="form-grid">
        <TextField label="College Code" name="collegeCode" value={values.collegeCode} onChange={handleChange} error={errors.collegeCode} required placeholder="e.g. GIT001" />
        <TextField label="College Name" name="name" value={values.name} onChange={handleChange} error={errors.name} required placeholder="e.g. Greenfield Institute of Technology" />
        <TextField label="Principal Name" name="principalName" value={values.principalName} onChange={handleChange} placeholder="e.g. Dr. Anjali Mehta" />
        <TextField label="Accreditation" name="accreditation" value={values.accreditation} onChange={handleChange} placeholder="e.g. NAAC A++" />
        <TextField label="Email" name="email" type="email" value={values.email} onChange={handleChange} error={errors.email} placeholder="info@college.edu" />
        <TextField label="Phone" name="phone" value={values.phone} onChange={handleChange} placeholder="+91-20-25551234" />
        <TextField label="Website" name="website" value={values.website} onChange={handleChange} placeholder="https://college.edu" />
        <TextField label="Established Date" name="establishedDate" type="date" value={values.establishedDate} onChange={handleChange} />
        <TextField label="Address" name="address" value={values.address} onChange={handleChange} fullWidth placeholder="Street address" />
        <TextField label="City" name="city" value={values.city} onChange={handleChange} />
        <TextField label="State" name="state" value={values.state} onChange={handleChange} />
        <TextField label="Pincode" name="pincode" value={values.pincode} onChange={handleChange} />
        <TextField label="Country" name="country" value={values.country} onChange={handleChange} />
        <SelectField label="Status" name="status" value={values.status} onChange={handleChange} options={STATUS_OPTIONS} />
      </div>

      <div className="modal-footer" style={{ padding: '20px 0 0', borderTop: 'none' }}>
        <button type="button" className="btn btn-secondary" onClick={onCancel} disabled={submitting}>
          Cancel
        </button>
        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? 'Saving…' : 'Save College'}
        </button>
      </div>
    </form>
  );
}
