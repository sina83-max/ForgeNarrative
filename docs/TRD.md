# Technical Requirements Document (TRD)
## NarrativeForge – Event-Driven Multi-Agent AI Storytelling Platform

**Version:** 1.0 (Decision Locked)  
**Date:** 2026-12-15  
**Audience:** Project Owner + AI Coding Agents + Future Maintainers  
**Purpose:** Portfolio project + deep educational experience in Kafka, Event-Driven Architecture, Spring, and Multi-Agent LLMs

---

## 1. Project Vision & Goals

### 1.1 Vision
NarrativeForge is a real-time collaborative AI storytelling platform. Users create stories and submit "events" (plot points, character actions, twists). These events flow through Apache Kafka. Specialized AI agents (Plot, Character, Consistency, Narrator, Critic) react asynchronously, generate contributions, maintain coherence, and produce narrative updates that are pushed back to clients in real time.

### 1.2 Primary Goals
- **Educational:** Deep, hands-on mastery of Kafka (topics, partitions, keys, consumer groups, ordering, retries, DLQ), Event-Driven Architecture, Spring Kafka, Spring AI, and multi-agent patterns.
- **Portfolio:** A distinctive, modern, demoable project that showcases production-grade thinking (event contracts, observability, resilience, clean architecture).
- **Fun Factor:** Building an AI Dungeon Master / collaborative fiction engine keeps motivation high.

### 1.3 Non-Goals (Out of Scope for v1)
- Production multi-tenancy / billing
- Complex user authentication (simple API keys or none for MVP)
- Mobile apps
- Extremely high throughput (we optimize for clarity and correctness first)
- Fine-tuning models

---

## 2. Locked Technical Decisions

### 2.1 Architecture Style
- **Modular Monolith** (recommended starting point)
  - Single deployable Spring Boot application
  - Clear package boundaries by domain (story, agent, notification, shared)
  - Designed so modules can later be extracted into microservices with minimal change
- Event-driven communication via Kafka even inside the monolith (agents never call each other directly)

**Rationale:** Easier local development, simpler debugging, still forces proper EDA discipline. Perfect for portfolio + learning.

### 2.2 Technology Stack (Locked)

| Category              | Choice                              | Version / Notes                          | Rationale |
|-----------------------|-------------------------------------|------------------------------------------|---------|
| Language              | Java                                | 21 (LTS)                                 | Virtual threads, modern features |
| Framework             | Spring Boot                         | **4.1.x or 4.2.0**                       | Current supported line (Dec 2026) |
| Messaging             | Spring Kafka                        | Latest compatible                        | First-class Kafka support |
| AI Framework          | Spring AI                           | **2.1.0**                                | Excellent Ollama support, ChatClient, tools |
| LLM Runtime           | Ollama (local)                      | Latest                                   | Free, private, offline-capable, educational |
| Recommended Models    | llama3.2 / mistral / qwen2.5        | 7B–14B range                             | Good quality/speed balance |
| Database              | PostgreSQL                          | 16+                                      | Reliable, JSON support |
| Vector Store          | pgvector extension                  | Latest                                   | Story memory / RAG for Consistency Agent |
| Build Tool            | Maven                               | 3.9+                                     | Familiar, good Spring support |
| Infrastructure        | Docker Compose                      | -                                        | Kafka (KRaft), Postgres, Ollama, optional Redis |
| Real-time Delivery    | Spring WebSocket or SSE             | -                                        | Story updates to clients |
| Schema Format (MVP)   | JSON + Jackson                      | -                                        | Simple; can migrate to Avro later |
| Observability         | Micrometer + Actuator + structured logging | -                                   | Correlation IDs across events |

**Explicitly Rejected for MVP:**
- Kafka Streams / ksqlDB (keep it pure consumers first)
- Avro/Schema Registry (add later if needed)
- Kubernetes (Docker Compose is enough)
- Cloud LLM APIs as primary (Ollama first for cost + privacy + learning)

### 2.3 Kafka Design (Locked)

#### Topics

| Topic Name                | Purpose                                      | Key                  | Partitions (dev) | Retention | Notes |
|---------------------------|----------------------------------------------|----------------------|------------------|-----------|-------|
| `story.events`            | User-submitted story events                  | `storyId`            | 6                | 7 days    | Main entry point |
| `agent.requests`          | Tasks dispatched to agents                   | `storyId`            | 6                | 3 days    | Command-style |
| `agent.responses`         | Outputs from individual agents               | `storyId`            | 6                | 3 days    | |
| `story.updates`           | Final aggregated narrative updates           | `storyId`            | 6                | 7 days    | Consumed by notification |
| `story.dlq`               | Dead Letter Queue                            | `storyId`            | 3                | 14 days   | Failed processing |

**Key Design Rules:**
- Always key by `storyId` → guarantees ordering of events for the same story.
- Consumer groups:
  - `plot-agent-group`
  - `character-agent-group`
  - `consistency-agent-group`
  - `narrator-agent-group`
  - `critic-agent-group` (optional in early phases)
  - `story-aggregator-group`
  - `notification-group`
- Use manual acknowledgment + idempotency keys where needed.
- Enable DLQ pattern for poison messages.

### 2.4 Core Domain Concepts

- **Story**: Aggregate root. Has title, genre, style, current summary, list of events.
- **StoryEvent**: Immutable fact submitted by a user or system (e.g. "The dragon awakens").
- **AgentTask / AgentRequest**: Command sent to a specific agent type.
- **AgentResponse**: Result produced by an agent (text + metadata + confidence).
- **StoryUpdate**: Final narrative contribution ready for clients.
- **StoryMemoryChunk**: Embedded piece of previous narrative for RAG.

### 2.5 Agent Contracts (High-Level)

| Agent              | Responsibility                                      | Input                          | Output |
|--------------------|-----------------------------------------------------|--------------------------------|--------|
| **PlotAgent**      | Advance plot, introduce complications, resolve arcs | Story context + new event     | Plot contribution |
| **CharacterAgent** | Develop characters, reactions, dialogue             | Story context + event         | Character beats |
| **ConsistencyAgent** | Check coherence, retrieve relevant past context (RAG) | Event + embeddings          | Consistency report + relevant memory |
| **NarratorAgent**  | Write polished narrative prose                      | Aggregated agent outputs      | Final narrative paragraph(s) |
| **CriticAgent**    | Quality, safety, style adherence (optional)         | Proposed narrative            | Score + suggestions |

Agents communicate **only** via Kafka. No direct method calls between agents.

### 2.6 API Surface (MVP)

- `POST /api/v1/stories` – Create story
- `GET  /api/v1/stories/{id}` – Get story state
- `POST /api/v1/stories/{id}/events` – Submit a new story event
- `GET  /api/v1/stories/{id}/timeline` – Get ordered events + updates
- WebSocket `/ws/stories/{id}` or SSE endpoint for live updates

### 2.7 Data Model (Core Tables)

- `stories` (id, title, genre, style_prompt, summary, status, created_at, updated_at)
- `story_events` (id, story_id, content, author, sequence, created_at)
- `story_updates` (id, story_id, content, source_agents, created_at)
- `story_embeddings` (id, story_id, chunk_text, embedding vector, metadata)

Use UUIDs for all IDs. Soft deletes preferred.

---

## 3. Non-Functional Requirements

- **Ordering:** Strict per-story ordering via Kafka key.
- **Resilience:** Retries with exponential backoff + DLQ.
- **Observability:** Every event carries `correlationId` / `traceId`. Structured JSON logging.
- **Idempotency:** Agents must be safe to re-process the same request.
- **Local-first:** Everything runs with `docker compose up`.
- **Testability:** Testcontainers for Kafka + Postgres in integration tests.
- **Documentation:** Architecture diagrams, event schemas, and README must stay up to date.

---

## 4. Security (MVP Level)

- No real auth for early phases (or simple API key header).
- Later: Spring Security + JWT if desired.
- Input sanitization before sending to LLMs.
- Rate limiting on event submission (per story / global).

---

## 5. Explicit Decision Log

| Decision                          | Choice                  | Why |
|-----------------------------------|-------------------------|-----|
| Monolith vs Microservices         | Modular Monolith first  | Faster feedback, still teaches EDA |
| Schema format                     | JSON                    | Simplicity for learning |
| LLM provider                      | Ollama (local)          | Cost, privacy, offline |
| Vector DB                         | pgvector                | One less moving part |
| Real-time protocol                | WebSocket (preferred) or SSE | Good enough for demos |
| Build tool                        | Maven                   | Wide adoption |
| Java version                      | 21                      | LTS + virtual threads |

---

## 6. Success Criteria for Portfolio

A strong portfolio submission should demonstrate:
1. Clear event contracts and topic design
2. Proper use of Kafka keys for ordering
3. Multiple cooperating agents
4. RAG / memory for consistency
5. Clean Spring Boot structure
6. Docker Compose one-command startup
7. Good README with architecture diagram and demo script
8. Discussion of trade-offs (choreography vs orchestration, latency, failure modes)

---

**This TRD is the single source of truth.**  
Any significant deviation requires updating this document and the decision log.
