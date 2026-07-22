import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from 'recharts';

export default function ChannelChart({ data }) {
  return (
    <div className="card">
      <h2>Fraud Rate by Channel</h2>
      <p className="desc">Percentage of transactions flagged, per channel</p>
      <ResponsiveContainer width="100%" height={220}>
        <BarChart data={data} layout="vertical" margin={{ left: 10 }}>
          <CartesianGrid strokeDasharray="3 3" stroke="#22304A" horizontal={false} />
          <XAxis type="number" stroke="#7C8AA8" fontSize={11} unit="%" />
          <YAxis type="category" dataKey="channel" stroke="#7C8AA8" fontSize={12} width={110} />
          <Tooltip
            contentStyle={{ background: '#111A2C', border: '1px solid #22304A', fontSize: 12 }}
            labelStyle={{ color: '#E7ECF6' }}
          />
          <Bar dataKey="fraudRatePct" fill="#F5A623" radius={[0, 4, 4, 0]} />
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
}