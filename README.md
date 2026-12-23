# softplat-bikemonitor

Real-time bike-sharing monitoring platform for the **Software Platforms 2026/2027** group project.

It ingests the live state of Milan's **BikeMi** stations, crosses it with local weather,
enriches it with computed indicators, and exposes search and aggregations through a REST API.

## Architecture

```text
[CityBikes API] --+
                  +--poll--> [Ingestion] --async (RabbitMQ)--> [Enrichment] --+--> [MongoDB]  raw history
[Open-Meteo API]--+                                                           +--> [Elasticsearch]  enriched
                                                                                      ^
[User] --sync (REST)--> [Gateway] --------- search & aggregations ---------------------+
```

- **ingestion** polls the CityBikes and Open-Meteo APIs and publishes one message per station to RabbitMQ.
- **enrichment** consumes the queue, computes the indicators (fill rate, EMPTY/FULL tags, demand spikes, ...),
  stores raw readings in MongoDB and indexes the enriched documents in Elasticsearch.
- **gateway** exposes a REST API to search stations and run aggregations over Elasticsearch.
- **common** holds the DTOs shared between services (`StationReading`, `EnrichedStation`, `Weather`).

Async (RabbitMQ) between ingestion and enrichment gives decoupling and fault tolerance: if enrichment is
down, ingestion keeps collecting and messages wait in a durable queue, so nothing is lost.

## Run the whole platform

```bash
docker compose up --build
```

This starts RabbitMQ, MongoDB, Elasticsearch and the three services (pinned image versions, no `:latest`).

- RabbitMQ management UI: http://localhost:15672 (user `softplat`, pass `softplat`)
- Elasticsearch: http://localhost:9200
- Gateway API: http://localhost:8080

### Example requests

```bash
curl 'http://localhost:8080/api/stations'
curl 'http://localhost:8080/api/stations?status=EMPTY'
curl 'http://localhost:8080/api/stations?name=Duomo'
curl 'http://localhost:8080/api/stations/<stationId>'
curl 'http://localhost:8080/api/stats/saturation'
```

## Local development (without Docker for the Java services)

Start just the infrastructure, then run a service from your IDE or with Maven:

```bash
docker compose up rabbitmq mongodb elasticsearch
./mvnw -pl ingestion -am spring-boot:run     # or enrichment / gateway
```

Each service reads its connection settings from `src/main/resources/application.properties`,
with sensible `localhost` defaults.

## Project layout

```
softplat-bikemonitor/
├── pom.xml                (parent, multi-module)
├── docker-compose.yml
├── common/                (shared DTOs)
├── ingestion/             (poller -> RabbitMQ)
├── enrichment/            (RabbitMQ -> MongoDB + Elasticsearch)
└── gateway/               (REST API over Elasticsearch)
```

## TODO (next steps)

- [ ] Parse the full CityBikes `extra` fields and map coordinates to a real area/neighbourhood.
- [ ] Add a bundled data snapshot as a fallback in ingestion (demo must work if the API is down).
- [ ] Replace the in-memory `delta` with a MongoDB lookup of the previous reading.
- [ ] Real Elasticsearch aggregations in the gateway (avg fill rate per area, dry vs rainy usage).
- [ ] Unit tests per service + at least one integration test.
- [ ] Documentation: architecture, per-service contracts, design motivation, deployment notes.
