# Smart Sagar

[Open the live demo](https://smart-sagar-production.up.railway.app/) · [API explorer](https://smart-sagar-production.up.railway.app/docs) · [Readiness](https://smart-sagar-production.up.railway.app/actuator/health/readiness)

[![Verify Smart Sagar](https://github.com/VimanshaMishra/Smart-Sagar/actions/workflows/verify.yml/badge.svg)](https://github.com/VimanshaMishra/Smart-Sagar/actions/workflows/verify.yml)

A Java 21 and React marine dashboard for the Indian coast. Browse marine species, compare weather, explore INCOIS fishing advisories and NFDB market prices, and follow an incident drill across two signed-in sessions.

**Training only.** No rescue authority is contacted. Drill boundaries, stations and signal quality are illustrative. Potential fishing zones indicate possible fish aggregation, not permission to fish or safe conditions. Use fictitious vessel and crew data. Submitted positions are stored and drill coordinates are shared with operators. This app does not provide navigation or emergency guidance.

## Coastal data

- `GET /api/zones` reads the [INCOIS WebGIS](https://incois.gov.in/MarineFisheries/PfzWebGis) WFS layer. Each zone has an ID, coastal sector and MultiLineString paths in longitude, latitude order. Check the official advisory for validity and local restrictions.
- `GET /api/market/prices` reads the [NFDB FMPIS price dashboard](https://fmpisnfdb.in/prices) for Sassoon Dock retail market, Mumbai (state 15, market 123). Rupees per kg are shown by size. A range spans reported sizes for the species.
- Both endpoints return `{source, date, checkedAt, items}`. The latest available reporting day is limited to today or yesterday in India. An empty list means no recent records. Railway refreshes every 15 minutes. On failure, a previously verified response may be served for up to 40 minutes from its check time, then requests fail with 502. These public dashboard interfaces can change. Run `CHECK_COASTAL_FEEDS=yes ./mvnw -Dtest=CoastalFeedsTest test` from backend to check connectivity.
- The previous array responses are available at `/api/zones/training` and `/api/training/market/prices`. Admin edits and drill alerts use the separate training catalog. They cannot overwrite public observations.

## Run locally

Install Docker with Compose. On Apple Silicon enable x86 emulation for the PostGIS image.

```sh
./ops/setup.sh
docker compose --profile monitor up --build -d
```

Open [Smart Sagar](http://localhost:8080), [Swagger UI](http://localhost:8080/docs), [Prometheus](http://localhost:19090) or [Grafana](http://localhost:13000/d/smart-sagar). Set APP_PORT in the ignored .env file if 8080 is busy. The setup script creates unique local secrets only on first run. Keep .env private. The initial administrator uses ADMIN_EMAIL and ADMIN_PASSWORD. Grafana uses admin and the same local password. Change both for a shared installation.

1. Open **Sign in** and create a test account.
2. Sign in as administrator in another browser. In **Account**, assign OPERATOR to a second test account. Role changes revoke its sessions.
3. In **SOS drill**, record a simulation. A signed-in operator can acknowledge, claim and resolve the drill. Open **Timeline** to inspect the history. Unacknowledged drills escalate after ten minutes.
4. Explore **Fishing zones** and **Species**. Select a price on **Overview** to estimate catch value. Vessel and occurrence records remain available through the API. Use **Weather** to request [Open-Meteo](https://open-meteo.com/) observations.

Stop with `docker compose --profile monitor down`. Database and Kafka volumes persist.

## Architecture

```mermaid
flowchart LR
    UI[React + Leaflet] --> API[Spring MVC + Spring Security]
    API --> DB[(PostgreSQL + PostGIS)]
    API --> Cache[Caffeine and optional Redis]
    API --> Weather[Open-Meteo]
    DB --> Poller[Outbox publisher]
    Poller --> Kafka[Kafka]
    Kafka --> Worker[Notification worker]
    Poller -->|Single instance mode| Worker
    Worker --> DB
    Worker -->|STOMP invalidation| UI
    API --> Metrics[Prometheus + Grafana]
```

- A single Docker image serves the UI and REST API. Flyway initializes PostgreSQL. Hibernate validates schema mappings at startup.
- Login issues a 10-minute signed token and a rotating seven-day refresh token. Session hashes are checked on authenticated requests. Logout revokes both tokens. Browser tokens stay in memory. Registration grants FISHERMAN only. Email verification and password recovery are outside the demo.
- The database scopes idempotency keys to account IDs. Incident writes, history and outbox inserts commit together. A worker leases rows with SKIP LOCKED. Consumer deduplication uses a unique event ID. Failed publishes use exponential backoff and move to a replayable queue after eight attempts. Notification delivery means receipt by the application, not an external radio, SMS or email provider.
- PostGIS uses GiST indexes, nearest-neighbor geography queries and boundary-inclusive ST_Covers. The API restricts vessel history to the owner. Operators and admins can see the drill queue. Resolve requires the assigned operator and the expected incident version.
- Weather requests use deadlines, a bounded retry, circuit breaker and five-minute cache. Redis is optional. Each result includes an observation time. Weather coordinates are sent to Open-Meteo and recorded in the snapshot table.
- The observation snapshot contains 212 records aggregated by year for six species in India during 2010–2025. Reporting effort varies. No population size or extinction risk can be inferred. The compatibility endpoint /api/fish/predict computes a hypothetical index starting at 100. Its history is public. Do not enter personal data.
- Swagger and OpenAPI are available at /docs and /v3/api-docs. Public reads include /api/species, /api/observations, /api/stations/nearest and /api/zones/nearby. Use lat and lng for coordinates. Operator transitions use PUT /api/incidents/{id}?state=ACKNOWLEDGED&version=1. Researchers and admins can import dated counts via POST /api/research/observations. Admin endpoints manage roles, prices, polygons, stations, audit events and publish retries.

## Verification

```sh
(cd backend && ./mvnw verify)
(cd frontend && npm ci && npm run lint && npm run build)
node --env-file=.env ops/smoke.mjs
docker run --rm --network smart-sagar_default -i grafana/k6:0.57.0 run - < ops/load.js
```

The integration suite requires Docker, including access to the Docker socket for Testcontainers. For Colima, set DOCKER_HOST to unix://$HOME/.colima/default/docker.sock and TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE to /var/run/docker.sock. Use Node 24 or later. The smoke script creates synthetic records in the local demo. It checks eight concurrent requests with one idempotency key, zone detection, WebSocket updates and all five workflow states.

An initial local Docker run of the filtered species endpoint recorded **920 requests, zero HTTP failures and 33.94 ms p95** over 20 seconds with ten virtual users and 200 ms think time. This measurement used the seven-row demo catalog. A separate transactional integration test exercises 100,000 generated rows. Run your own test before making capacity claims.

### Repeated catalog reads under load

The same local Docker endpoint was exercised before and after adding a five-minute Caffeine cache with at most 256 pages. Cache keys include page number, page size and species filter. The catalog is read-only via the app. Direct database edits can take up to five minutes to appear.

| 500 virtual users, 15 seconds | Completed | HTTP failures | Requests/s | p95 |
| --- | ---: | ---: | ---: | ---: |
| Database on every request | 8,029 | 0 | 504 | 1,680 ms |
| Cached catalog pages | 18,054 | 0 | 1,182 | 527 ms |

Each run hit the same filtered first page of the seven-row catalog with 200 ms between requests. k6 shared a 4-vCPU Colima VM with the application. These are two individual runs. Both missed the 300 ms p95 threshold at 500 users. Results do not establish production capacity or write performance.

```sh
docker run --rm --network smart-sagar_default -e VUS=500 -e DURATION=15s -i grafana/k6:0.57.0 run - < ops/load.js
```

The backend verification step generates a JaCoCo report in backend/target/site/jacoco/index.html. GitHub Actions also checks the containerized workflow with Kafka and a real WebSocket client.

## Deployment and data

The Dockerfile builds the web bundle and executable JAR. Configure DB_URL (JDBC PostgreSQL URL), DB_USERNAME, DB_PASSWORD, JWT_SECRET (at least 32 random characters) and PORT. Provision PostGIS and allow Flyway to create its extension or install the extension first. Use ADMIN_EMAIL and ADMIN_PASSWORD (16+ characters) for first bootstrap. Existing accounts are never promoted at startup. Set SPRING_PROFILES_ACTIVE=demo only for sample data.

Single-instance deployments use an in-process cache and the durable database outbox. ENABLE_REDIS=true requires REDIS_URL. ENABLE_KAFKA=true requires KAFKA_BOOTSTRAP_SERVERS and a sagar-incidents topic. Compose uses isolated broker and cache networks without public ports. Set ALLOWED_ORIGINS for trusted frontend origins. Serve the browser and WebSocket on the same origin. Check /actuator/health/readiness on the single-port image and /readyz on Compose. Keep the separate management port internal.

This release targets a **new PostgreSQL database**. It never imports an existing MySQL deployment automatically. Preserve a backup and migrate into a separate empty environment without demo seeding. Map enum strings, foreign keys, timestamps and identifiers, reset identity sequences, compare row counts and spatial results, and verify account ownership before switching traffic. Never publish database exports or secrets. Rotate any real credentials previously committed to Git history.

For public use beyond a portfolio demo, add a vetted data-retention policy, trusted proxy and shared rate limiting, abuse prevention and a backup and recovery process. The demo has no external emergency integration.
