import { useState } from 'react';

// initialExpense: present when editing an existing row (pre-fills the form
// and swaps the heading/button copy); omitted/null when adding a new one.
export default function ExpenseForm({ onClose, onSubmit, submitting, onValidationError, initialExpense }) {
  const isEditing = Boolean(initialExpense);
  const [amount, setAmount] = useState(initialExpense ? String(initialExpense.amount) : '');
  const [remark, setRemark] = useState(initialExpense ? initialExpense.remark : '');

  function handleSubmit(event) {
    event.preventDefault();

    // Intentionally no upper-bound check here (the backend caps amount at
    // 10000 via @Max on ExpenseRequest) -- this is left client-unvalidated
    // on purpose so an over-limit submission is a way to exercise the
    // backend's validation error path end-to-end from the UI.
    if (!amount || Number(amount) <= 0) {
      onValidationError('Amount must be a positive number.');
      return;
    }
    if (!remark.trim()) {
      onValidationError('Remark is required.');
      return;
    }

    onSubmit({ amount: Number(amount), remark: remark.trim() });
  }

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal" onClick={(event) => event.stopPropagation()}>
        <h2>{isEditing ? 'Edit Expense' : 'Add Expense'}</h2>
        <form onSubmit={handleSubmit}>
          <label className="form-field">
            Amount
            <input
              type="number"
              min="1"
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

          <div className="modal__actions">
            <button type="button" onClick={onClose} disabled={submitting}>
              Cancel
            </button>
            <button type="submit" className="primary" disabled={submitting}>
              {submitting ? 'Saving…' : isEditing ? 'Save Changes' : 'Save Expense'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
