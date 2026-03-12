# K-Book 🎫

> A high-performance, event-driven booking and ticketing system built with Java Spring Boot and Apache Kafka — designed for high-concurrency seat reservations with real-time observability.

---

## ✨ Features

| Feature | Description |
|---|---|
| 🔒 **Concurrency Control** | `ReentrantLock`-based seat locking to prevent double-booking under high traffic |
| 📨 **Event-Driven Architecture** | Apache Kafka decouples booking logic from analytics and reporting services |
| 📊 **Real-Time Analytics** | Async Kafka consumer tracks booking trends and event popularity |
| 📡 **System Observability** | Micrometer + Prometheus metrics exposed via Spring Actuator |
| 🌐 **RESTful API** | Clean endpoints for managing events, locking seats, and confirming reservations |

---

## 🛠 Tech Stack

- **Framework:** Spring Boot 3.x
- **Messaging:** Apache Kafka
- **Concurrency:** Java `java.util.concurrent` (ReentrantLock)
- **Monitoring:** Micrometer, Prometheus, Spring Actuator
- **Testing:** JUnit 5, Mockito
- **Build Tool:** Maven

---

## 🏗 Project Structure

```
src/main/java/com/kbook/
├── controller/          # REST Endpoints (EventController)
├── service/             # Business logic (Seat locking, Booking flow)
├── kafka/               # Producers and Consumers (Event messaging)
├── metrics/             # Custom Micrometer counters and gauges
├── model/               # Domain entities (Event, Booking, SeatLock)
└── BookApplication.java # Entry point
```

---

## ⚙️ How It Works

```
User Request
    │
    ▼
[ EventService ]  ──── ReentrantLock ──── Verify availability + create SeatLock
    │
    ▼
[ EventProducer ] ──── Kafka ──────────── Push message to `booking-topic`
    │
    ▼
[ AnalyticsConsumerService ] ────────────  Update business metrics asynchronously
    │
    ▼
[ MetricsService ] ──── Prometheus ─────── Expose metrics at /actuator/prometheus
```

1. **Lock** — `EventService` acquires a local lock, verifies availability, and creates a temporary `SeatLock`.
2. **Produce** — On confirmation, `EventProducer` publishes a message to the `booking-topic` Kafka topic.
3. **Consume** — `AnalyticsConsumerService` listens asynchronously, updating metrics without blocking the user response.
4. **Observe** — All activity is tracked via `MetricsService` and available at `/actuator/prometheus`.

---

## 🚦 Getting Started

### Prerequisites

- Java 17+
- Maven 3.6+
- Apache Kafka (local or via Docker)

### Installation

```bash
# 1. Clone the repository
git clone https://github.com/your-username/k-book.git
cd k-book

# 2. Configure Kafka
# Edit src/main/resources/application.properties
# Default: spring.kafka.bootstrap-servers=localhost:9092

# 3. Build and run
mvn clean install
mvn spring-boot:run
```

### Quick Start with Docker (Kafka)

```bash
docker run -d --name kafka \
  -p 9092:9092 \
  -e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 \
  apache/kafka:latest
```

---

## 🧪 Testing

```bash
mvn test
```

| Test Class | Coverage |
|---|---|
| `EventServiceTest` | Seat locking, expiry logic, race condition handling |
| `ContextLoadsTest` | Spring container and Kafka bean initialization |

---

## 📡 API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/events` | List all events |
| `POST` | `/api/events/{id}/lock` | Lock a seat for an event |
| `POST` | `/api/events/{id}/confirm` | Confirm a seat reservation |
| `GET` | `/actuator/prometheus` | Prometheus metrics |

---

## 🛣 Roadmap

- [ ] Distributed locking with **Redis** for multi-instance scaling
- [ ] Frontend dashboard for real-time seat availability visualization
- [ ] Persistent storage with **PostgreSQL** or **MongoDB**
- [ ] Dead Letter Queue (DLQ) handling for failed Kafka messages

---

## 🤝 Contributing

Contributions are welcome! Please open an issue first to discuss what you'd like to change.

---


---

*Developed as a deep-dive into event-driven microservices and concurrent programming.*
