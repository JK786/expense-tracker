import { useEffect } from 'react';

const DISPLAY_DURATION_MS = 20000;

export default function Toast({ message, type, onClose }) {
  useEffect(() => {
    const timer = setTimeout(onClose, DISPLAY_DURATION_MS);
    return () => clearTimeout(timer);
    // Restart the 20s timer only when a new toast actually appears, not on
    // every unrelated re-render of the parent (even if onClose's reference
    // happens to change between renders).
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [message, type]);

  return (
    <div className={`toast toast--${type}`} role={type === 'error' ? 'alert' : 'status'}>
      <span className="toast__message">{message}</span>
      <button type="button" className="toast__close" onClick={onClose} aria-label="Dismiss notification">
        ×
      </button>
    </div>
  );
}
