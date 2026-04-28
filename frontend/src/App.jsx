import { useWebSocket } from "./hooks/useWebSocket";
import { OrderVolumeCard } from "./components/OrderVolumeCard";
import { InventoryCard } from "./components/InventoryCard";
import { PaymentRateCard } from "./components/PaymentRateCard";

export default function App() {
  const { orders, inventory, payments } = useWebSocket(
    "http://localhost:8081/ws"
  );

  return (
    <div className="min-h-screen bg-gray-100 p-8">
      <h1 className="text-2xl font-bold text-gray-800 mb-8">
        E-commerce Analytics Dashboard
      </h1>
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <OrderVolumeCard orders={orders} />
        <InventoryCard inventory={inventory} />
        <PaymentRateCard payments={payments} />
      </div>
    </div>
  );
}
