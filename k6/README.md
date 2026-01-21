# RDB Only Architecture - Performance Testing Guide

## Architecture Overview

This is the **RDB Only** architecture implementation for performance benchmarking. All data operations go through the relational database (H2) without any caching layer.

### Stack
- **Database**: H2 (in-memory)
- **ORM**: Hibernate/JPA
- **Connection Pool**: HikariCP
- **Batch Size**: 100

### Performance Optimizations
- HikariCP connection pool tuned (max: 20, min-idle: 5)
- JDBC batch inserts enabled (batch_size: 100)
- Ordered inserts/updates for batch optimization
- Open-in-view disabled to prevent lazy loading issues
- Immutable entity pattern for thread safety

---

## Quick Start

### 1. Start the Application

```bash
./gradlew bootRun
```

The application will start on `http://localhost:8080`

### 2. Prepare Test Data (Optional)

Create initial data for read tests:

```bash
# Create 10,000 products for testing
curl -X POST http://localhost:8080/api/products/bulk \
  -H "Content-Type: application/json" \
  -d '[{"name":"Product 1","price":10000,"description":"Test product"}]'
```

### 3. Run Performance Tests

#### Read Performance Test
Tests single product retrieval under increasing load.

```bash
k6 run k6/read-test.js
```

#### Write Performance Test
Tests single product creation under load.

```bash
k6 run k6/write-test.js
```

#### Bulk Write Test
Tests batch insertion performance (100 products per request).

```bash
k6 run k6/bulk-write-test.js
```

#### Mixed Workload Test
Simulates realistic traffic with 80% reads and 20% writes.

```bash
k6 run k6/mixed-test.js
```

#### Stress Test
Pushes the system to find breaking points.

```bash
k6 run k6/stress-test.js
```

### Custom Base URL

To test a different environment:

```bash
BASE_URL=http://your-server:8080 k6 run k6/read-test.js
```

---

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/products` | Create single product |
| POST | `/api/products/bulk` | Create multiple products |
| GET | `/api/products/{id}` | Get product by ID |
| GET | `/api/products` | List products (paginated) |
| PUT | `/api/products/{id}` | Update product |
| DELETE | `/api/products/{id}` | Delete product |

---

## Test Scenarios

### 1. Read Test
- **Purpose**: Measure read latency under concurrent load
- **Load Pattern**: Ramp from 10 to 200 concurrent users
- **Duration**: ~6 minutes
- **Target**: Random product IDs (1-10000)

### 2. Write Test
- **Purpose**: Measure write latency and throughput
- **Load Pattern**: Ramp from 5 to 50 concurrent users
- **Duration**: ~4 minutes

### 3. Bulk Write Test
- **Purpose**: Measure batch insert performance
- **Load Pattern**: 10 concurrent users, 100 items per batch
- **Duration**: 5 minutes

### 4. Mixed Test
- **Purpose**: Realistic workload simulation
- **Pattern**: 80% reads, 20% writes
- **Load Pattern**: Up to 100 concurrent users
- **Duration**: ~13 minutes

### 5. Stress Test
- **Purpose**: Find system breaking point
- **Pattern**: Ramp from 50 to 1000 req/sec
- **Duration**: ~11 minutes

---

## Expected Results (RDB Only)

As a baseline without caching, expect:

| Metric | Expected Range |
|--------|----------------|
| Single Read (p95) | 10-50ms |
| Single Write (p95) | 20-100ms |
| Bulk Write (100 items) | 100-500ms |
| Max Throughput | 500-1000 req/sec |

These numbers will vary based on:
- Hardware specs
- Database type (H2 vs MySQL vs PostgreSQL)
- Network latency
- JVM warm-up time

---

## Key Metrics to Monitor

- **http_req_duration**: Request latency
- **http_reqs**: Request throughput
- **errors**: Error rate
- **vus**: Active virtual users

## Troubleshooting

### Connection Pool Exhausted
Increase `maximum-pool-size` in `application.yml`:
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 50
```

### Slow Batch Inserts
Verify batch settings:
```yaml
spring:
  jpa:
    properties:
      hibernate:
        jdbc:
          batch_size: 100
          order_inserts: true
```

### Out of Memory
Increase JVM heap size:
```bash
./gradlew bootRun -J-Xmx2g
```
