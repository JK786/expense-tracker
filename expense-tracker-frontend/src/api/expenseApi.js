const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:5000';

/**
 * Reads the JSON body if present and throws an Error carrying the backend's
 * message when the response isn't ok, so callers can show it to the user.
 */
async function parseResponse(response) {
  const body = await response.json().catch(() => null);

  if (!response.ok) {
    const message = body?.errors?.join(', ') || `Request failed with status ${response.status}`;
    throw new Error(message);
  }

  return body;
}

// GET /expenses is not wrapped in the { data, errors } envelope — it's returned as-is.
export async function fetchExpenses(page = 0, size = 10) {
  const response = await fetch(`${API_BASE_URL}/expenses?page=${page}&size=${size}`);
  return parseResponse(response);
}

// POST /expense and DELETE /expense/{id} share the { data, errors } envelope:
// errors is null on success (payload is in data), a string list on failure.
// Unwrap .data here so callers just get the payload they care about.
export async function createExpense({ amount, remark }) {
  const response = await fetch(`${API_BASE_URL}/expense`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ amount, remark }),
  });
  const body = await parseResponse(response);
  return body.data;
}

// PUT /expense/{id} takes the full expense object (same shape GET returns),
// per the backend contract -- id/createdAt ride along but only amount/remark
// are actually applied server-side.
export async function updateExpense(expense) {
  const response = await fetch(`${API_BASE_URL}/expense/${expense.id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(expense),
  });
  const body = await parseResponse(response);
  return body.data;
}

export async function deleteExpense(id) {
  const response = await fetch(`${API_BASE_URL}/expense/${id}`, {
    method: 'DELETE',
  });
  const body = await parseResponse(response);
  return body.data;
}
