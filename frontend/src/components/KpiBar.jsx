export default function KpiBar({ summary }) {
  if (!summary) return null;

  const cards = [
    { label: 'Total Transactions', value: summary.totalTransactions.toLocaleString(), tone: 'brand' },
    { label: 'Predicted Fraud', value: summary.predictedFraudCount.toLocaleString(), tone: 'alert' },
    { label: 'Review Queue', value: summary.reviewQueueCount.toLocaleString(), tone: 'caution' },
    { label: 'Fraud Rate', value: `${summary.fraudRatePct.toFixed(2)}%`, tone: 'alert' },
  ];

  return (
    <div className="kpi-bar">
      {cards.map((c) => (
        <div key={c.label} className="kpi-card">
          <div className="kpi-label">{c.label}</div>
          <div className={`kpi-value tone-${c.tone}`}>{c.value}</div>
        </div>
      ))}
    </div>
  );
}