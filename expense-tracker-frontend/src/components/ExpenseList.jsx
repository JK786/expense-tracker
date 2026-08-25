export default function ExpenseList({ expenses, onEdit, onDelete, deletingId,onPreDelete }) {
  if (expenses.length === 0) {
    return <p className="expense-list__empty">No expenses to show.</p>;
  }

  return (
    <ul className="expense-list">
      {expenses.map((expense) => (
        <li key={expense.id} className="expense-list__row">
          <div className="expense-list__details">
            <span className="expense-list__remark">{expense.remark}</span>
            <span className="expense-list__date">
              {new Date(expense.createdAt).toLocaleString()}
            </span>
          </div>

          {expense.amount > 300 && <span className="expense-list__amount_high"> {expense.amount}</span>}

          {expense.amount <= 300 && <span className="expense-list__amount"> {expense.amount}</span>}

          <button
            type="button"
            className="expense-list__delete"
            onClick={() => onPreDelete(expense.id)}
            disabled={deletingId === expense.id}
            aria-label={`Delete expense: ${expense.remark}`}
          >
            {deletingId === expense.id ? 'Deleting…' : 'Delete'}
          </button>
          <button
            type="button"
            className="expense-list__edit"
            onClick={() => onEdit(expense)}
            disabled={deletingId === expense.id}
            aria-label={`Edit expense: ${expense.remark}`}
          >
            Edit
          </button>
        </li>
      ))}
    </ul>
  );
}
