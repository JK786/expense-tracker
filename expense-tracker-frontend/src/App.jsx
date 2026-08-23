import { useCallback, useEffect, useState } from 'react';
import { createExpense, deleteExpense, fetchExpenses } from './api/expenseApi';
import TotalSummary from './components/TotalSummary';
import ExpenseList from './components/ExpenseList';
import Pagination from './components/Pagination';
import ExpenseForm from './components/ExpenseForm';
import './App.css';

const PAGE_SIZE = 10;

export default function App() {
  const [expenses, setExpenses] = useState([]);
  const [total, setTotal] = useState(0);
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);
  const [listError, setListError] = useState('');

  const [isFormOpen, setIsFormOpen] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [formError, setFormError] = useState('');

  const [deletingId, setDeletingId] = useState(null);
  const [deleteError, setDeleteError] = useState('');

  const loadExpenses = useCallback(async (page) => {
    setLoading(true);
    setListError('');
    try {
      const data = await fetchExpenses(page, PAGE_SIZE);
      setExpenses(data.expenses.items);
      setTotal(data.total);
      setCurrentPage(data.expenses.currentPage);
      setTotalPages(data.expenses.pageNumber);
    } catch (err) {
      setListError(err.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadExpenses(currentPage);
    // Only re-run when the page changes; loadExpenses is stable via useCallback.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [currentPage]);

  async function handleAddExpense(payload) {
    setSubmitting(true);
    setFormError('');
    try {
      await createExpense(payload);
      setIsFormOpen(false);
      // New expenses sort to the top (newest first), so jump back to page 0
      // to reveal it. If we're already there, just reload.
      if (currentPage === 0) {
        await loadExpenses(0);
      } else {
        setCurrentPage(0);
      }
    } catch (err) {
      setFormError(err.message);
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDelete(id) {
    setDeletingId(id);
    setDeleteError('');
    try {
      await deleteExpense(id);
      // If that was the last item on a page beyond the first, step back a page.
      const isLastItemOnPage = expenses.length === 1 && currentPage > 0;
      const targetPage = isLastItemOnPage ? currentPage - 1 : currentPage;
      if (targetPage === currentPage) {
        await loadExpenses(currentPage);
      } else {
        setCurrentPage(targetPage);
      }
    } catch (err) {
      setDeleteError(err.message);
    } finally {
      setDeletingId(null);
    }
  }

  return (
    <div className="app">
      <header className="app__header">
        <h1>Expense Tracker</h1>
        <button type="button" className="primary" onClick={() => setIsFormOpen(true)}>
          + Add Expense
        </button>
      </header>

      <TotalSummary total={total} />

      {listError && <p className="error-banner">{listError}</p>}
      {deleteError && <p className="error-banner">{deleteError}</p>}

      {loading ? (
        <p>Loading expenses…</p>
      ) : (
        <>
          <ExpenseList expenses={expenses} onDelete={handleDelete} deletingId={deletingId} />
          <Pagination currentPage={currentPage} totalPages={totalPages} onPageChange={setCurrentPage} />
        </>
      )}

      {isFormOpen && (
        <ExpenseForm
          onClose={() => {
            setIsFormOpen(false);
            setFormError('');
          }}
          onSubmit={handleAddExpense}
          submitting={submitting}
          error={formError}
        />
      )}
    </div>
  );
}
