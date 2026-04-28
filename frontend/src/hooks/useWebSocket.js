import { useEffect, useRef, useState } from "react";
import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";

export function useWebSocket(url) {
  const [orders, setOrders] = useState([]);
  const [inventory, setInventory] = useState({});
  const [payments, setPayments] = useState([]);
  const clientRef = useRef(null);

  useEffect(() => {
    const client = new Client({
      webSocketFactory: () => new SockJS(url),
      onConnect: () => {
        client.subscribe("/topic/orders", (msg) => {
          const event = JSON.parse(msg.body);
          setOrders((prev) => [event, ...prev].slice(0, 50));
        });

        client.subscribe("/topic/inventory", (msg) => {
          const event = JSON.parse(msg.body);
          setInventory((prev) => ({ ...prev, [event.productId]: event }));
        });

        client.subscribe("/topic/payments", (msg) => {
          const event = JSON.parse(msg.body);
          setPayments((prev) => [event, ...prev].slice(0, 50));
        });
      },
      onDisconnect: () => console.log("WebSocket disconnected"),
      reconnectDelay: 3000,
    });

    client.activate();
    clientRef.current = client;

    return () => client.deactivate();
  }, [url]);

  return { orders, inventory, payments };
}
