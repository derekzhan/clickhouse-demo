# ClickHouse Demo (Spring Boot)

## Quick Start

```bash
# 1) Start ClickHouse
docker compose up -d

# 2) Run Spring Boot app
cd app
mvn spring-boot:run
```

## Test

```bash
# Bulk generate data
curl -X POST http://localhost:8080/events/bulk -H 'Content-Type: application/json' -d '{"count": 50000, "deviceRange": 200}'

# Hour stats
curl "http://localhost:8080/stats/hour?from=2025-11-24T00:00:00&to=2025-11-26T00:00:00&eventType=motion"

# Day top devices
curl "http://localhost:8080/stats/day/top-devices?day=2025-11-25&limit=10&eventType=motion"
```
