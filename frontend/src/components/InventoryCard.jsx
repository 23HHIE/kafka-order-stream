export function InventoryCard({ inventory }) {
  const items = Object.values(inventory);

  return (
    <div className="bg-white rounded-2xl shadow p-6">
      <h2 className="text-lg font-semibold text-gray-700 mb-4">Inventory Levels</h2>
      {items.length === 0 ? (
        <p className="text-gray-400 text-sm">Waiting for inventory events…</p>
      ) : (
        <ul className="space-y-2">
          {items.map((item) => (
            <li key={item.productId} className="flex justify-between items-center">
              <span className="text-sm text-gray-600">{item.productName}</span>
              <span
                className={`text-sm font-bold ${
                  item.currentStock < 20 ? "text-red-500" : "text-green-600"
                }`}
              >
                {item.currentStock} units
              </span>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
