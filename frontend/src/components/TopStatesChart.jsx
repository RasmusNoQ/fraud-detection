import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from 'recharts';

export default function TopStatesChart({ data }) {
  return (
    <div className="card">
      <h2>Top 5 Fraudulent States</h2>
      <p className="desc">Ranked by flagged transaction count</p>
      <ResponsiveContainer width="100%" height={220}>
        <BarChart data={data} layout="vertical" margin={{ left: 10 }}>
          <CartesianGrid strokeDasharray="3 3" stroke="#22304A" horizontal={false} />
          <XAxis type="number" stroke="#7C8AA8" fontSize={11} />
          <YAxis type="category" dataKey="state" stroke="#7C8AA8" fontSize={12} width={80} />
          <Tooltip
            contentStyle={{ background: '#111A2C', border: '1px solid #22304A', fontSize: 12 }}
            labelStyle={{ color: '#E7ECF6' }}
          />
          <Bar dataKey="flaggedCount" fill="#FF5D6C" radius={[0, 4, 4, 0]} />
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
}