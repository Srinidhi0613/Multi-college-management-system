export function validateRequired(values, requiredFields) {
  const errors = {};
  requiredFields.forEach((field) => {
    const value = values[field];
    if (value === undefined || value === null || String(value).trim() === '') {
      errors[field] = 'This field is required';
    }
  });
  return errors;
}

export function validateEmail(value) {
  if (!value) return null;
  const re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  return re.test(value) ? null : 'Enter a valid email address';
}
