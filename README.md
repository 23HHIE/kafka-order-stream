# E-commerce Analytics Platform

Streams order, inventory, and payment events through Kafka and shows them on a live dashboard. Built to understand how Kafka fits into a real backend, not just as a message queue but as the thing that lets multiple consumers process the same event independently.

Stack: Java 21, Spring Boot 3, Kafka (KRaft), PostgreSQL, React + Vite, Docker Compose, GitHub Actions

---

## How it works

`event-producer` runs scheduled simulators that publish events to three Kafka topics every second. `analytics-consumer` has three consumer groups reading those same topics:

- **analytics-group** writes events to PostgreSQL
- **websocket-group** pushes events to the browser in real time via STOMP/WebSocket
- **dlt-group** handles messages that failed processing after retries

The React dashboard connects over WebSocket and updates automatically as events come in.

```
event-producer
    |
    └── publishes to Kafka
            |
            ├── analytics-group  →  PostgreSQL
            ├── websocket-group  →  browser (WebSocket)
            └── dlt-group        →  dead letter topic handler
                                         |
                                    React dashboard
```

The reason this uses Kafka instead of writing directly to the database: the producer doesn't need to know what happens downstream. The two consumers (db + websocket) are completely independent — adding a third one later doesn't touch the producer at all.

---

## Dead letter topic

Each `@KafkaListener` uses `@RetryableTopic` with exponential backoff (3 attempts: 1s, 2s, 4s). If a message still fails after all retries, it goes to `order-events-dlt` instead of being dropped. The dlt-group consumer picks it up and logs it. This is the part I found most useful to understand — in production you'd want failed events somewhere inspectable, not just gone.

---

## Running it

Requires Docker Desktop.

```bash
git clone https://github.com/<your-username>/ecommerce-analytics-platform.git
cd ecommerce-analytics-platform
docker compose up --build
```

Kafka takes about 30 seconds to become healthy, then:

- http://localhost:5173 — dashboard
- http://localhost:8080 — event producer
- http://localhost:8081 — analytics consumer

To stop: `docker compose down -v`

---

## CI

GitHub Actions runs three jobs on push to main: unit tests for the producer, integration tests for the consumer (uses `@EmbeddedKafka` + H2, no external services needed), and a Docker Compose smoke test that starts the full stack and checks the consumer receives a test event.
