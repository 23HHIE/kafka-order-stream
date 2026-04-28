import { LineChart, Line, XAxis, YAxis, Tooltip, ResponsiveContainer } from "recharts";

export function OrderVolumeCard({ orders }) {
  const chartData = orders.slice(0, 20).reverse().map((o, i) => ({
    name: i,
    amount: o.totalAmount,
  }));

  return (
    <div className="bg-white rounded-2xl shadow p-6">
      <h2 className="text-lg font-semibold text-gray-700 mb-1">Order Volume</h2>
      <p className="text-3xl font-bold text-indigo-600 mb-4">{orders.length} orders</p>
      <ResponsiveContainer width="100%" height={120}>
        <LineChart data={chartData}>
          <XAxis dataKey="name" hide />
          <YAxis hide />
          <Tooltip formatter={(v) => `$${v.toFixed(2)}`} />
          <Line type="monotone" dataKey="amount" stroke="#6366f1" dot={false} strokeWidth={2} />
        </LineChart>
      </ResponsiveContainer>
    </div>
  );
}
