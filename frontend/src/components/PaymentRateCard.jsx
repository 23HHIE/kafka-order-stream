export function PaymentRateCard({ payments }) {
  const paid = payments.filter((p) => p.status === "PAID").length;
  const total = payments.filter((p) => p.status !== "PENDING").length;
  const rate = total === 0 ? 0 : ((paid / total) * 100).toFixed(1);

  return (
    <div className="bg-white rounded-2xl shadow p-6">
      <h2 className="text-lg font-semibold text-gray-700 mb-1">Payment Success Rate</h2>
      <p className="text-3xl font-bold text-green-600 mb-2">{rate}%</p>
      <p className="text-sm text-gray-400">
        {paid} paid / {total - paid} failed (last {payments.length} events)
      </p>
    </div>
  );
}
