import { useState } from 'react';

// Mirrors ExpenseRequest.MAX_AMOUNT on the backend -- kept in sync manually
// since there's no shared contract between the two codebases.
const MAX_AMOUNT = 10000;

export default function ExpenseForm({ onClose, onSubmit, submitting, error }) {
  const [amount, setAmount] = useState('');
  const [remark, setRemark] = useState('');
  const [formError, setFormError] = useState('');

  function handleSubmit(event) {
    event.preventDefault();

    if (!amount || Number(amount) <= 0) {
      setFormError('Amount must be a positive number.');
      return;
    }
    if (Number(amount) > MAX_AMOUNT) {
      setFormError(`Amount must not exceed ${MAX_AMOUNT}.`);
      return;
    }
    if (!remark.trim()) {
      setFormError('Remark is required.');
      return;
    }

    setFormError('');
    onSubmit({ amount: Number(amount), remark: remark.trim() });
  }

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal" onClick={(event) => event.stopPropagation()}>
        <h2>Add Expense</h2>
        <form onSubmit={handleSubmit}>
          <label className="form-field">
            Amount
            <input
              type="number"
              min="1"
              max={MAX_AMOUNT}
              step="1"
              value={amount}
              onChange={(event) => setAmount(event.target.value)}
              disabled={submitting}
              autoFocus
            />
          </label>
          <label className="form-field">
            Remark
            <input
              type="text"
              value={remark}
              onChange={(event) => setRemark(event.target.value)}
              disabled={submitting}
            />
          </label>

          {(formError || error) && <p className="form-error">{formError || error}</p>}

          <div className="modal__actions">
            <button type="button" onClick={onClose} disabled={submitting}>
              Cancel
            </button>
            <button type="submit" className="primary" disabled={submitting}>
              {submitting ? 'Saving…' : 'Save Expense'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
