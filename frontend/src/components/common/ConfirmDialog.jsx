import Modal from './Modal';
import { FiAlertTriangle } from 'react-icons/fi';

export default function ConfirmDialog({
  isOpen,
  title = 'Confirm Action',
  message,
  confirmLabel = 'Delete',
  onConfirm,
  onCancel,
  loading = false,
}) {
  return (
    <Modal
      isOpen={isOpen}
      onClose={onCancel}
      title={title}
      maxWidth="420px"
      footer={
        <>
          <button className="btn btn-secondary" onClick={onCancel} disabled={loading}>
            Cancel
          </button>
          <button className="btn btn-danger" onClick={onConfirm} disabled={loading}>
            {loading ? 'Processing…' : confirmLabel}
          </button>
        </>
      }
    >
      <div className="flex items-center gap-12">
        <div
          className="stat-card-icon icon-bg-rose"
          style={{ width: 44, height: 44, flexShrink: 0 }}
        >
          <FiAlertTriangle />
        </div>
        <p className="text-secondary" style={{ fontSize: '0.9rem', lineHeight: 1.5 }}>
          {message}
        </p>
      </div>
    </Modal>
  );
}
