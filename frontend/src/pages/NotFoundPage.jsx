import { Link } from 'react-router-dom';
import { FiAlertCircle } from 'react-icons/fi';

export default function NotFoundPage() {
  return (
    <div className="flex flex-col items-center justify-center" style={{ minHeight: '60vh', textAlign: 'center', gap: 16 }}>
      <FiAlertCircle size={48} color="var(--color-primary)" />
      <h1 className="page-title">404 — Page Not Found</h1>
      <p className="text-secondary">The page you're looking for doesn't exist or has been moved.</p>
      <Link to="/" className="btn btn-primary">
        Back to Dashboard
      </Link>
    </div>
  );
}
