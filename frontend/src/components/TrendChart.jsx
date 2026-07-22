import { LineChart, Line, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid, Legend } from 'recharts';

export default function TrendChart({ data }) {
  const formatted = data.map((d) => ({
    ...d,
    label: new Date(d.minuteBucket).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
  }));

  return (
    <div className="card">
      <h2>Live Transaction Trend</h2>
      <p className="desc">Last 30 minutes, per-minute buckets</p>
      <ResponsiveContainer width="100%" height={220}>
        <LineChart data={formatted}>
          <CartesianGrid strokeDasharray="3 3" stroke="#22304A" />
          <XAxis dataKey="label" stroke="#7C8AA8" fontSize={11} />
          <YAxis stroke="#7C8AA8" fontSize={11} />
          <Tooltip
            contentStyle={{ background: '#111A2C', border: '1px solid #22304A', fontSize: 12 }}
            labelStyle={{ color: '#E7ECF6' }}
          />
          <Legend wrapperStyle={{ fontSize: 12 }} />
          <Line type="monotone" dataKey="transactionCount" name="Transactions" stroke="#7C93FF" strokeWidth={2} dot={false} />
          <Line type="monotone" dataKey="flaggedCount" name="Flagged" stroke="#FF5D6C" strokeWidth={2} dot={false} />
        </LineChart>
      </ResponsiveContainer>
    </div>
  );
}