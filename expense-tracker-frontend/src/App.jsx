import { useCallback, useEffect, useState } from 'react';
import { createExpense, deleteExpense, fetchExpenses, updateExpense } from './api/expenseApi';
import TotalSummary from './components/TotalSummary';
import ExpenseList from './components/ExpenseList';
import Pagination from './components/Pagination';
import ExpenseForm from './components/ExpenseForm';
import Toast from './components/Toast';
import ConfirmationPopup from './components/ConfirmationPopup'
import './App.css';

const PAGE_SIZE = 10;

export default function App() {
  const [expenses, setExpenses] = useState([]);
  const [total, setTotal] = useState(0);
  const [totalCountOfExpenses, setTotalCountOfExpenses] = useState(0);
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);

  // null (closed) | 'add' | the expense object being edited
  const [formTarget, setFormTarget] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const [deletingId, setDeletingId] = useState(null);
  const [confirmationId, setConfirmationId] = useState(null)

  // Single-slot toast: a new call replaces whatever's currently showing.
  const [toast, setToast] = useState(null); // { message, type: 'success' | 'error' } | null

  const showToast = useCallback((message, type) => {
    setToast({ message, type });
  }, []);

  const closeToast = useCallback(() => {
    setToast(null);
  }, []);

  const loadExpenses = useCallback(
    async (page) => {
      setLoading(true);
      try {
        const data = await fetchExpenses(page, PAGE_SIZE);
        setExpenses(data.expenses.items);
        setTotal(data.total);
        setTotalCountOfExpenses(data.expenses.totalItems);
        setCurrentPage(data.expenses.currentPage);
        setTotalPages(data.expenses.pageNumber);
      } catch (err) {
        showToast(err.message, 'error');
      } finally {
        setLoading(false);
      }
    },
    [showToast]
  );

  useEffect(() => {
    loadExpenses(currentPage);
    // Only re-run when the page changes; loadExpenses is stable via useCallback.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [currentPage]);

  async function handleAddExpense(payload) {
    setSubmitting(true);
    try {
      await createExpense(payload);
      setFormTarget(null);
      showToast('Expense added successfully.', 'success');
      // New expenses sort to the top (newest first), so jump back to page 0
      // to reveal it. If we're already there, just reload.
      if (currentPage === 0) {
        await loadExpenses(0);
      } else {
        setCurrentPage(0);
      }
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setSubmitting(false);
    }
  }

  async function handleUpdateExpense(existingExpense, payload) {
    setSubmitting(true);
    try {
      // PUT takes the full object as received from GET -- id and createdAt
      // ride along even though the backend only applies amount/remark.
      await updateExpense({
        id: existingExpense.id,
        amount: payload.amount,
        remark: payload.remark,
        createdAt: existingExpense.createdAt,
      });
      setFormTarget(null);
      showToast('Expense updated successfully.', 'success');
      // Editing doesn't change createdAt (the sort key), so the row stays on
      // the same page in the same position -- just refetch it in place.
      await loadExpenses(currentPage);
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setSubmitting(false);
    }
  }

  // Single onSubmit handed to ExpenseForm regardless of add/edit mode --
  // it dispatches based on what formTarget currently holds.
  function handleFormSubmit(payload) {
    if (formTarget && formTarget !== 'add') {
      return handleUpdateExpense(formTarget, payload);
    }
    return handleAddExpense(payload);
  }

  async function handlePreDelete(id) {
    setConfirmationId(id);
  }

  async function handleDelete(id) {
    setConfirmationId(0)

    setDeletingId(id);
    try {
      const message = await deleteExpense(id); // backend's own confirmation message
      showToast(message, 'success');
      // If that was the last item on a page beyond the first, step back a page.
      const isLastItemOnPage = expenses.length === 1 && currentPage > 0;
      const targetPage = isLastItemOnPage ? currentPage - 1 : currentPage;
      if (targetPage === currentPage) {
        await loadExpenses(currentPage);
      } else {
        setCurrentPage(targetPage);
      }
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setDeletingId(null);
    }
  }

  //Functionality just to clear the screen in the FE , until refresh. 
  async function clearScreen() {
    console.log('Clearing');
    setExpenses([]);
  } 

  return (
    <div className="app">
      <header className="app__header">
        <h1>Expense Tracker</h1>
        <button type="button" className="primary" onClick={() => setFormTarget('add')}>
          + Add Expense
        </button>

         <button type="button" className="primary" onClick={() => showToast('I do not know your name', 'success')}>
          What is my name?
        </button>

         <button type="button" className="primary" onClick={() => clearScreen()}>
          Clear screen
        </button>

      </header>

      <TotalSummary total={total} totalCountOfExpenses={totalCountOfExpenses} />

      {loading ? (
        <p>Loading expenses…</p>
      ) : (
        <>
          <ExpenseList
            expenses={expenses}
            onEdit={(expense) => setFormTarget(expense)}
            onDelete={handleDelete}
            deletingId={deletingId}
            onPreDelete={handlePreDelete}
          />
          <Pagination currentPage={currentPage} totalPages={totalPages} onPageChange={setCurrentPage} />
        </>
      )}

      {formTarget && (
        <ExpenseForm
          onClose={() => setFormTarget(null)}
          onSubmit={handleFormSubmit}
          onValidationError={(message) => showToast(message, 'error')}
          submitting={submitting}
          initialExpense={formTarget === 'add' ? null : formTarget}
        />
      )}

      {toast && <Toast message={toast.message} type={toast.type} onClose={closeToast} />}

      {confirmationId  && <ConfirmationPopup message="Are you sure you want to delete this row1?" confirmationId={confirmationId} onConfirm={handleDelete} onCancel={setConfirmationId}/>}
    </div>
  );
}
