import { classNames } from '../../utils/formatters';

export function TextField({ label, name, value, onChange, error, required, type = 'text', placeholder, fullWidth, ...rest }) {
  return (
    <div className={classNames('form-field', fullWidth && 'full-width')}>
      <label className="form-label" htmlFor={name}>
        {label} {required && <span className="required">*</span>}
      </label>
      <input
        id={name}
        name={name}
        type={type}
        className={classNames('form-input', error && 'has-error')}
        value={value ?? ''}
        onChange={(e) => onChange(name, e.target.value)}
        placeholder={placeholder}
        {...rest}
      />
      {error && <span className="form-error">{error}</span>}
    </div>
  );
}

export function SelectField({ label, name, value, onChange, error, required, options, placeholder = 'Select…', fullWidth }) {
  return (
    <div className={classNames('form-field', fullWidth && 'full-width')}>
      <label className="form-label" htmlFor={name}>
        {label} {required && <span className="required">*</span>}
      </label>
      <select
        id={name}
        name={name}
        className={classNames('form-select', error && 'has-error')}
        value={value ?? ''}
        onChange={(e) => onChange(name, e.target.value)}
      >
        <option value="">{placeholder}</option>
        {options.map((opt) => (
          <option key={opt.value} value={opt.value}>
            {opt.label}
          </option>
        ))}
      </select>
      {error && <span className="form-error">{error}</span>}
    </div>
  );
}

export function TextAreaField({ label, name, value, onChange, error, required, fullWidth, rows = 3 }) {
  return (
    <div className={classNames('form-field', fullWidth && 'full-width')}>
      <label className="form-label" htmlFor={name}>
        {label} {required && <span className="required">*</span>}
      </label>
      <textarea
        id={name}
        name={name}
        rows={rows}
        className={classNames('form-textarea', error && 'has-error')}
        value={value ?? ''}
        onChange={(e) => onChange(name, e.target.value)}
      />
      {error && <span className="form-error">{error}</span>}
    </div>
  );
}
