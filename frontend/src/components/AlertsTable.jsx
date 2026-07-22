export default function AlertsTable({ alerts }) {
  return (
    <div className="card span-full">
      <h2>Recent Review Queue</h2>
      <p className="desc">Latest transactions flagged by the model or rule engine</p>
      <table>
        <thead>
          <tr>
            <th>Transaction ID</th>
            <th>State</th>
            <th>Channel</th>
            <th>Amount (₦)</th>
            <th>Risk</th>
            <th>Rule Hits</th>
          </tr>
        </thead>
        <tbody>
          {alerts.map((a) => (
            <tr key={a.transactionId}>
              <td>{a.transactionId}</td>
              <td>{a.state}</td>
              <td>{a.channel}</td>
              <td>{Math.round(a.amount).toLocaleString()}</td>
              <td className={a.fraudProbability > 0.5 ? 'tone-alert' : 'tone-caution'}>
                {(a.fraudProbability * 100).toFixed(1)}%
              </td>
              <td>{a.ruleHits || '—'}</td>
            </tr>
          ))}
          {alerts.length === 0 && (
            <tr><td colSpan={6} style={{ color: '#7C8AA8', textAlign: 'center' }}>No alerts yet</td></tr>
          )}
        </tbody>
      </table>
    </div>
  );
}