import { useEffect, useState, useCallback } from 'react';
import { fetchDashboardSummary } from './api/client';
import KpiBar from './components/KpiBar';
import TopStatesChart from './components/TopStatesChart';
import ChannelChart from './components/ChannelChart';
import TrendChart from './components/TrendChart';
import AlertsTable from './components/AlertsTable';

const POLL_INTERVAL_MS = 3000; // "real-time" here means frequent polling, not a push socket -
                                 // simple, robust, and plenty fast enough for a fraud-ops dashboard.
                                 // Swap for a WebSocket/SSE subscription later if you need sub-second updates.

export default function App() {
  const [summary, setSummary] = useState(null);
  const [error, setError] = useState(null);
  const [lastUpdated, setLastUpdated] = useState(null);

  const load = useCallback(async () => {
    try {
      const data = await fetchDashboardSummary();
      setSummary(data);
      setError(null);
      setLastUpdated(new Date());
    } catch (e) {
      setError(e.message);
    }
  }, []);

  useEffect(() => {
    load();
    const interval = setInterval(load, POLL_INTERVAL_MS);
    return () => clearInterval(interval);
  }, [load]);

  return (
    <div className="app">
      <header className="app-header">
        <div>
          <h1>Vigil — Fraud Operations Dashboard</h1>
          <p className="sub">Real-time transaction monitoring</p>
        </div>
        <div className="status">
          {error ? (
            <span className="tone-alert">Backend unreachable — {error}</span>
          ) : (
            <span className="tone-safe">
              Live · last updated {lastUpdated ? lastUpdated.toLocaleTimeString() : '—'}
            </span>
          )}
        </div>
      </header>

      <KpiBar summary={summary} />

      {summary && (
        <div className="grid">
          <TopStatesChart data={summary.top5FraudulentStates} />
          <ChannelChart data={summary.channelBreakdown} />
          <TrendChart data={summary.perMinuteTrend} />
          <AlertsTable alerts={summary.recentAlerts} />
        </div>
      )}

      {!summary && !error && <p className="loading">Loading dashboard…</p>}
    </div>
  );
}