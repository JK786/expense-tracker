export default function Pagination({ currentPage, totalPages, onPageChange }) {
  if (totalPages <= 1) {
    return null;
  }

  const isFirstPage = currentPage <= 0;
  const isLastPage = currentPage >= totalPages - 1;

  return (
    <div className="pagination">
      <button type="button" onClick={() => onPageChange(currentPage - 1)} disabled={isFirstPage}>
        Previous
      </button>
      <span className="pagination__status">
        Page {currentPage + 1} of {totalPages}
      </span>
      <button type="button" onClick={() => onPageChange(currentPage + 1)} disabled={isLastPage}>
        Next
      </button>
    </div>
  );
}
