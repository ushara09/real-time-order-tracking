# Real-Time Order Tracking System

A microservices-based order tracking system built with Spring Boot, Kafka, and MySQL. This system demonstrates event-driven architecture where order creation events are published to Kafka and consumed by a separate service for real-time order status updates.

### Components

- **Order Service**: REST API for creating and retrieving orders. Publishes order events to Kafka.
- **Order Event Consumer**: Consumes order events from Kafka and updates order status in the database.
- **Kafka**: Message broker for event streaming between services.
- **Zookeeper**: Required for Kafka coordination.
- **MySQL**: Shared database for both services (running on port 3307 to avoid conflicts with local MySQL).

## Prerequisites

- Docker and Docker Compose installed
- At least 4GB of available RAM
- Ports available: 8080, 3307, 9092, 2181

## Quick Start

### 1. Start All Services

Navigate to the `infra` directory and start all services:

```bash
cd infra
docker-compose up -d --build
```

This command will:
- Build Docker images for `order-service` and `order-event-consumer`
- Start Zookeeper, Kafka, MySQL, and both Spring Boot services
- Wait for MySQL to be healthy before starting the application services

### 2. Verify Services Are Running

Check the status of all containers:

```bash
docker-compose ps
```

You should see all services with status "Up" or "Up (healthy)".

### 3. View Logs

View logs from all services:

```bash
docker-compose logs -f
```

View logs from a specific service:

```bash
docker-compose logs -f order-service
docker-compose logs -f order-event-consumer
```

### 4. Wait for Services to Start

Wait approximately 30-60 seconds for all services to fully start. You can monitor the logs to see when they're ready:

```bash
docker-compose logs -f order-service | grep -i "started"
```

## Testing the Flow

#### 1. Create an Order

```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-123",
    "totalAmount": 99.99
  }'
```

**Expected Response:**
```json
{
  "id": 1,
  "customerId": "customer-123",
  "total": 99.99,
  "status": "PENDING",
  "createdAt": "2024-01-15T10:30:00"
}
```

#### 2. Retrieve an Order

Replace `{id}` with the order ID from the create response:

```bash
curl http://localhost:8080/orders/{id}
```

**Expected Response:**
```json
{
  "id": 1,
  "customerId": "customer-123",
  "total": 99.99,
  "status": "CREATED",
  "createdAt": "2024-01-15T10:30:00"
}
```

Note: The status may change from `CREATED` to `CONFIRMED` as the event consumer processes the order.

#### 3. Verify Database

Check if the order was saved in MySQL:

```bash
docker-compose exec mysql mysql -uuser -ppassword order_service_db -e "SELECT * FROM orders;"
```

#### 4. Verify Kafka Events

Check if the order event was published to Kafka:

docker exec -it kafka \
kafka-console-consumer \
--bootstrap-server localhost:9092 \
--topic order.created \
--from-beginning

docker exec -it kafka \
kafka-console-consumer \
--bootstrap-server localhost:9092 \
--topic order.status.updated \
--from-beginning

#### 5. Check Event Consumer Logs

Verify that the event consumer processed the order:

```bash
docker-compose logs order-event-consumer | grep -i "order"
```

## Service Management

### Stop All Services

```bash
cd infra
docker-compose down
```

### Stop and Remove Volumes (including database data)

```bash
docker-compose down -v
```

### Restart a Specific Service

```bash
docker-compose restart order-service
docker-compose restart order-event-consumer
```

### Rebuild and Restart

```bash
docker-compose down
docker-compose up -d --build
```

### View Service Status

```bash
docker-compose ps
```

## Configuration

### Environment Variables

The services use environment variables that can be overridden in `docker-compose.yml`:

- `SPRING_DATASOURCE_URL`: MySQL connection URL (default: `jdbc:mysql://localhost:3306/order_service_db`)
- `SPRING_DATASOURCE_USERNAME`: MySQL username (default: `user`)
- `SPRING_DATASOURCE_PASSWORD`: MySQL password (default: `password`)
- `SPRING_KAFKA_BOOTSTRAP_SERVERS`: Kafka bootstrap servers (default: `localhost:9092`)

### Database Configuration

- **Host**: `mysql` (inside Docker network) or `localhost:3307` (from host)
- **Database**: `order_service_db`
- **Username**: `user`
- **Password**: `password`
- **Root Password**: `rootpassword`

### Ports

- **Order Service**: 8080
- **MySQL**: 3307 (mapped from container port 3306)
- **Kafka**: 9092 (external), 29092 (internal Docker network)
- **Zookeeper**: 2181
