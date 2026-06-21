export default function CollegeSelector({ colleges, value, onChange, allowAll = true }) {
  return (
    <select className="filter-select" value={value} onChange={(e) => onChange(e.target.value)}>
      {allowAll && <option value="">All Colleges</option>}
      {colleges.map((c) => (
        <option key={c.id} value={c.id}>
          {c.name}
        </option>
      ))}
    </select>
  );
}
