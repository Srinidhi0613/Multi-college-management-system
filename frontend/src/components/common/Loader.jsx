import { classNames } from '../../utils/formatters';

export default function Loader({ size = 32, fullPage = false, label = 'Loading…' }) {
  const spinner = (
    <div className="flex flex-col items-center gap-12" style={{ padding: fullPage ? '60px 0' : '24px 0' }}>
      <span
        className={classNames('loader-spin')}
        style={{
          width: size,
          height: size,
          borderRadius: '50%',
          border: `${Math.max(2, size / 10)}px solid var(--border-color)`,
          borderTopColor: 'var(--color-primary)',
          display: 'inline-block',
          animation: 'spin 0.8s linear infinite',
        }}
      />
      {label && <span className="text-muted" style={{ fontSize: '0.82rem' }}>{label}</span>}
      <style>{`@keyframes spin { to { transform: rotate(360deg); } }`}</style>
    </div>
  );

  if (fullPage) {
    return (
      <div className="flex items-center justify-center" style={{ minHeight: '60vh' }}>
        {spinner}
      </div>
    );
  }
  return spinner;
}
