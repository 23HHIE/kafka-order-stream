# Real-time E-commerce Analytics Platform

A full-stack portfolio project that streams e-commerce events through Apache Kafka and displays live analytics on a React dashboard.

**Stack:** Java 21 · Spring Boot 3 · Apache Kafka (KRaft) · PostgreSQL 16 · React + Vite · Docker Compose · GitHub Actions

![dashboard screenshot placeholder](docs/screenshot.png)

---

## What It Does

A simulated e-commerce backend continuously publishes order, inventory, and payment events to Kafka. A consumer service processes those events in real time — persisting them to PostgreSQL and pushing live updates to the browser over WebSocket.

The dashboard refreshes automatically as events arrive, showing order volume, current inventory levels, and payment success rate.

---

## Architecture

```
event-producer (port 8080)
  └─ Simulators publish to Kafka every ~1s
       │
       ▼
  Kafka (KRaft, no Zookeeper)
  ├── order-events      (3 partitions)
  ├── inventory-events  (3 partitions)
  ├── payment-events    (3 partitions)
  └── order-events-dlt  (dead letter topic)
       │
       ▼
analytics-consumer (port 8081)
  ├── Group A (analytics-group)  → saves to PostgreSQL
  ├── Group B (websocket-group)  → pushes to React via WebSocket
  └── Group C (dlt-group)        → logs dead letter events
       │
       ▼
React frontend (port 5173)
  ├── Live updates via STOMP over SockJS WebSocket
  └── Historical data via REST API
```

The three consumer groups read the same topics independently. Adding or changing one group does not affect the others — this is the core value of Kafka's consumer group model.

---

## Key Design Decisions

**Why Kafka instead of a direct database write?**
The producer service has no knowledge of who consumes its events. Today there are two consumers (database + WebSocket); adding a third (e.g. email alerts) requires no changes to the producer.

**Dead Letter Topic (DLT)**
`@RetryableTopic` on each `@KafkaListener` retries failed events up to 3 times with exponential backoff (1s → 2s → 4s). Events that still fail after all retries are routed to `order-events-dlt` for inspection instead of being silently dropped.

**Partition key strategy**
`orderId` is used as the Kafka message key. This guarantees that all events for the same order always land on the same partition and are consumed in order.

**Type-safe deserialization across services**
Both services use `spring.json.type.mapping` to map short names (`order`, `inventory`, `payment`) to their respective model classes. The producer and consumer can have separate model packages without sharing code.

---

## Project Structure

```
ecommerce-analytics-platform/
├── event-producer/          # Spring Boot — Kafka producer + REST API
│   └── src/
│       ├── simulator/       # @Scheduled event generators
│       └── controller/      # POST /api/events/{type} for manual testing
├── analytics-consumer/      # Spring Boot — Kafka consumer + WebSocket + REST
│   └── src/
│       ├── consumer/        # AnalyticsConsumer, WebSocketConsumer, DltConsumer
│       ├── entity/          # JPA entities
│       └── controller/      # GET /api/analytics/* endpoints
├── frontend/                # React + Vite dashboard
│   └── src/
│       ├── hooks/           # useWebSocket (STOMP client)
│       └── components/      # OrderVolumeCard, InventoryCard, PaymentRateCard
├── docker-compose.yml       # Kafka + PostgreSQL + both services + frontend
└── .github/workflows/ci.yml # GitHub Actions CI
```

---

## Running Locally

**Prerequisites:** Docker Desktop

```bash
git clone https://github.com/<your-username>/ecommerce-analytics-platform.git
cd ecommerce-analytics-platform
docker compose up --build
```

Wait about 30 seconds for Kafka to become healthy, then open:

| URL | Service |
|-----|---------|
| http://localhost:5173 | React dashboard |
| http://localhost:8080 | Event producer API |
| http://localhost:8081 | Analytics consumer API |

The dashboard will start updating automatically as the simulators publish events.

**Manually trigger an event:**
```bash
curl -X POST http://localhost:8080/api/events/order \
  -H "Content-Type: application/json" \
  -d '{"orderId":"test-001","customerId":"cust-1","product":"Laptop Pro 15","quantity":2,"totalAmount":2999.99}'
```

**Stop everything:**
```bash
docker compose down -v
```

---

## CI/CD

GitHub Actions runs on every push to `main`:

1. **Unit tests** — event-producer Maven tests
2. **Integration tests** — analytics-consumer with `@EmbeddedKafka` and H2 (no external dependencies)
3. **E2E smoke test** — spins up the full Docker Compose stack, waits for Kafka health check, sends a test event, and verifies the consumer logs a response

---

## API Reference

**Event Producer** (`localhost:8080`)

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/events/order` | Publish a single order event |
| POST | `/api/events/inventory` | Publish a single inventory event |
| POST | `/api/events/payment` | Publish a single payment event |

**Analytics Consumer** (`localhost:8081`)

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/analytics/orders` | All stored order analytics |
| GET | `/api/analytics/inventory` | Latest inventory snapshots |
| GET | `/api/analytics/payments` | All stored payment analytics |

---

## What I Learned

- How Kafka consumer groups enable independent processing of the same event stream
- Why dead letter topics matter for production reliability (vs. silently dropping failed messages)
- How `@RetryableTopic` with exponential backoff reduces transient failure noise
- How to wire STOMP over SockJS for real-time browser updates from a Kafka consumer
- The difference between `auto-offset-reset: earliest` for catching up on backlog vs. live-only consumption
