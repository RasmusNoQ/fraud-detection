const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

export async function fetchDashboardSummary() {
  const res = await fetch(`${BASE_URL}/api/dashboard/summary`);
  if (!res.ok) throw new Error(`Dashboard summary request failed: ${res.status}`);
  return res.json();
}

export async function fetchRecentTransactions(limit = 20) {
  const res = await fetch(`${BASE_URL}/api/transactions/recent?limit=${limit}`);
  if (!res.ok) throw new Error(`Recent transactions request failed: ${res.status}`);
  return res.json();
}