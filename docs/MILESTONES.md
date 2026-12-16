# Project Milestones – NarrativeForge

**Philosophy:** Each phase produces a working, demoable increment. Prefer vertical slices over horizontal layers.

---

## Phase 0 – Foundation (Week 1)
**Goal:** Everything runs locally with one command.

**Deliverables:**
- Docker Compose with:
  - Kafka (KRaft mode preferred)
  - PostgreSQL + pgvector
  - Ollama (with at least one model pulled)
- Empty Spring Boot 4.1+/4.2 project (Maven)
- Basic health checks and Actuator
- Project structure following modular monolith layout
- README with `docker compose up` instructions

**Learning Focus:** Local infrastructure, Spring Boot 4 setup, Spring AI + Ollama hello-world.

**Done when:** You can start the stack and call a simple `/actuator/health` + a test ChatClient call to Ollama.

---

## Phase 1 – Story Core + Kafka Skeleton (Week 1–2)
**Goal:** Users can create stories and submit events that land in Kafka.

**Deliverables:**
- Domain model: Story, StoryEvent
- REST API: create story, submit event, get story
- Kafka producer for `story.events`
- Kafka topic configuration (NewTopic beans)
- Consumer that just logs the event (proof of pipeline)
- Correlation ID propagation
- Basic persistence in PostgreSQL

**Learning Focus:** Spring Kafka producers, topic configuration, message keys (`storyId`), basic consumer.

**Done when:** Submitting an event via API appears in Kafka and is consumed (visible in logs).

---

## Phase 2 – First Real Agent (Week 2–3)
**Goal:** One agent (PlotAgent or NarratorAgent) processes events and produces output.

**Deliverables:**
- `agent.requests` and `agent.responses` topics
- PlotAgent (or NarratorAgent) as a Kafka consumer
- Spring AI ChatClient integration with structured prompts
- AgentResponse published back to Kafka
- Simple aggregator that writes a StoryUpdate
- Job/status tracking (optional but recommended)

**Learning Focus:** Consumer groups, idempotent processing, prompt engineering, async LLM calls via events.

**Done when:** Submitting a story event eventually produces a generated narrative update stored in the database.

---

## Phase 3 – Multi-Agent Pipeline (Week 3–4)
**Goal:** Multiple specialized agents collaborate via events.

**Deliverables:**
- CharacterAgent + ConsistencyAgent
- ConsistencyAgent uses pgvector for simple RAG over previous story content
- Clear agent request/response contracts
- Aggregator that waits for (or smartly combines) agent outputs before producing final StoryUpdate
- DLQ topic and basic error handling

**Learning Focus:** Choreography-style multi-agent systems, RAG with Spring AI + pgvector, failure handling.

**Done when:** A single user event triggers multiple agents and results in a coherent narrative update.

---

## Phase 4 – Real-time Experience (Week 4–5)
**Goal:** Users see the story evolve live.

**Deliverables:**
- WebSocket (preferred) or SSE endpoint
- Notification service consuming `story.updates`
- Simple frontend (can be plain HTML + JS or minimal React/Vue)
- Live timeline view of the story

**Learning Focus:** Bridging event-driven backend to interactive clients.

**Done when:** Opening a story page and submitting events shows live updates without refresh.

---

## Phase 5 – Hardening & Portfolio Polish (Week 5–6)
**Goal:** Make it impressive and reliable.

**Deliverables:**
- Comprehensive README with architecture diagram, demo script, and learning notes
- Integration tests with Testcontainers (Kafka + Postgres)
- Better observability (structured logs, metrics, correlation)
- Input validation + basic rate limiting
- Sample stories / seed data
- Optional: CriticAgent, story branching, or simple style controls

**Learning Focus:** Production readiness patterns, testing event-driven systems, storytelling for interviews.

**Done when:** You can confidently demo the full flow and explain every architectural decision.

---

## Stretch Goals (Post-MVP)
- Extract one agent into a separate microservice
- Avro + Schema Registry
- Human-in-the-loop approval step
- Multiple concurrent stories with fair scheduling
- Agent memory / long-term character sheets
- Evaluation harness for agent quality

---

## Recommended Cadence
- Aim for one solid phase every 5–8 focused days.
- After each phase: commit, update README, record a short demo video or notes.
- Keep the decision log in TRD.md updated.
