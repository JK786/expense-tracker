export default function TotalSummary({ total , totalCountOfExpenses }) {

  return (
    <div className="total-summary">
      <span className="total-summary__label">Total Expenses</span>
      <span className="total-summary__value">{total}  ({totalCountOfExpenses})</span>
    </div>
  );
}
