# NarrativeForge

A real-time collaborative AI storytelling platform built as a **portfolio + educational** project. Users submit story events; specialized AI agents (Plot, Character, Consistency, Narrator, Critic) react asynchronously via Kafka, maintain coherence with RAG, and produce narrative updates pushed to clients in real time.

> Status: **Phase 0 – Foundation** (local stack + app skeleton). See [`docs/MILESTONES.md`](docs/MILESTONES.md).

## Tech stack (locked)

- Java 21, Spring Boot 4.2.x, Maven
- Apache Kafka (KRaft), Spring Kafka
- Spring AI 2.1.0 + Ollama (local LLMs) — *client wiring added in a later step*
- PostgreSQL 16 + pgvector
- Docker Compose

Authoritative decisions live in [`docs/TRD.md`](docs/TRD.md). Contracts and coding rules live in [`docs/AGENTS.md`](docs/AGENTS.md). Architecture overview: [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

## Prerequisites

- Docker + Docker Compose
- Java 21 and Maven 3.9+ (to run the app locally)

## One-command local infrastructure

Start Kafka (KRaft), PostgreSQL (+pgvector), and Ollama (and pull the default `llama3.2` model):

```bash
docker compose up -d
```

Check status:

```bash
docker compose ps
```

Notes:
- Kafka broker: `localhost:9092`
- PostgreSQL: `localhost:5432` (db/user/password: `narrativeforge` / `narrativeforge`)
- Ollama: `http://localhost:11434` (model `llama3.2` pulled by the `ollama-pull` init service)
- pgvector extension is enabled automatically via `docker/postgres/init/01-extensions.sql`.

To stop: `docker compose down` (add `-v` to also remove volumes).

## Run the application

```bash
mvn spring-boot:run
```

The app starts on `http://localhost:8080` by default.

## Health check (Actuator)

Spring Boot Actuator exposes operational endpoints. Verify the app is up:

```bash
curl http://localhost:8080/actuator/health
# {"status":"UP"}
```

Exposed endpoints (Phase 0): `health`, `info`. Configured in `src/main/resources/application.yml` under `management.endpoints.web.exposure.include`.

## Project structure (modular monolith)

```
com.narrativeforge
├── shared/          # events, messaging, shared domain
├── story/           # story aggregate, REST API, producers
├── agent/           # plot / character / consistency / narrator / critic
├── notification/    # WebSocket / SSE
└── config/          # Kafka topics, Spring AI, etc.
```

Agents communicate **only** via Kafka events (no direct calls). Every story message is keyed by `storyId` and carries a `correlationId`. See [`docs/AGENTS.md`](docs/AGENTS.md).

## What's next

Phase 1 wires the Story REST API, persistence, and the `story.events` Kafka producer/consumer. The Spring AI `ChatClient` (Ollama) integration is added when we start agent work (kept out of the skeleton on purpose for now).
