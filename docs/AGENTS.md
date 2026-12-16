# AGENTS.md – Contracts & Guidelines for AI Coding Agents
## NarrativeForge Project

This file is the **authoritative contract** for any AI coding agent (Cursor, Claude, Copilot, Aider, Continue, etc.) working on NarrativeForge.  
Human developers should also follow these rules.

---

## 1. Core Principles (Non-Negotiable)

1. **Event-Driven First**  
   Agents (software components) communicate **only** via Kafka events.  
   Never introduce direct method calls, REST calls, or shared mutable state between agent modules.

2. **storyId is Sacred**  
   Every Kafka message related to a story **must** use `storyId` as the message key.  
   This guarantees ordering per story.

3. **Idempotency Required**  
   Every consumer must be safe to process the same message more than once.  
   Use unique event IDs or request IDs for deduplication when necessary.

4. **Correlation is Mandatory**  
   Every event must carry a `correlationId` (and preferably `traceId` / `causationId`).  
   Propagate it across the entire flow.

5. **Fail Gracefully → DLQ**  
   Unrecoverable errors go to `story.dlq`.  
   Do not let poison messages block a partition forever.

6. **Local-First & Reproducible**  
   Everything must work with `docker compose up`.  
   No hidden cloud dependencies for the happy path.

7. **Prefer Clarity Over Cleverness**  
   This is an educational + portfolio project. Readable code and clear boundaries beat premature optimization.

---

## 2. Project Structure (Locked)

```
narrativeforge/
├── src/main/java/com/narrativeforge/
│   ├── NarrativeForgeApplication.java
│   ├── shared/                    # Events, common models, utils, Kafka config
│   ├── story/                     # Story aggregate, REST API, producers
│   ├── agent/                     # All agent consumers + prompts
│   │   ├── plot/
│   │   ├── character/
│   │   ├── consistency/
│   │   ├── narrator/
│   │   └── critic/                # Optional
│   ├── notification/              # WebSocket / SSE
│   └── config/                    # Kafka topics, Spring AI, etc.
├── src/main/resources/
│   ├── application.yml
│   └── prompts/                   # System prompts for agents (preferred)
├── docker-compose.yml
├── pom.xml
└── README.md
```

- Do **not** create deep nested packages without strong reason.
- Shared event classes live in `shared.events` or `shared.messaging`.

---

## 3. Event Contract Rules

### Required Fields on Almost Every Event
```json
{
  "eventId": "uuid",
  "storyId": "uuid",
  "correlationId": "uuid",
  "timestamp": "ISO-8601",
  "schemaVersion": "1.0",
  "type": "StoryEventSubmitted | AgentRequest | AgentResponse | StoryUpdateCreated | ..."
}
```

### Naming
- Event types: Past tense or clear intent (`StoryEventSubmitted`, `PlotAgentRequested`, `NarrativeUpdateGenerated`)
- Topics: lowercase, dot-separated (`story.events`, `agent.requests`)

### Versioning
- Include `schemaVersion` from day one.
- Prefer additive changes. Breaking changes require a new topic or major version discussion.

---

## 4. Agent Implementation Rules

Each agent must:
- Be a dedicated `@KafkaListener` (or set of listeners) in its own package.
- Have a clear system prompt (externalized if possible).
- Accept a strongly-typed request object.
- Produce a strongly-typed response object.
- Log with correlation ID.
- Handle timeouts and LLM failures (retry or send to DLQ).
- Never call another agent directly.

**Prompt Guidelines:**
- Keep system prompts focused and role-specific.
- Include relevant story context + the new event.
- Ask for structured output when useful (JSON mode via Spring AI).

---

## 5. Coding Standards

- Java 21 features are welcome (records, pattern matching, virtual threads, sequenced collections).
- Prefer constructor injection.
- Use `@ConfigurationProperties` for configuration.
- DTOs / events should be records where immutable.
- Avoid anemic domain models for the Story aggregate.
- Write unit tests for pure logic; integration tests (Testcontainers) for Kafka + DB flows.
- No `System.out.println`. Use SLF4J + structured logging.

---

## 6. What Agents (AI) Must NOT Do

- Do not introduce new Kafka topics without updating TRD.md and this file.
- Do not switch from Ollama to a cloud provider as the default.
- Do not add Spring Cloud, Kubernetes manifests, or complex service meshes in early phases.
- Do not create god classes that handle multiple agent responsibilities.
- Do not ignore the modular boundaries (story / agent / notification / shared).
- Do not hardcode model names or prompts deep inside business logic.

---

## 7. When Making Changes

1. Read TRD.md and this AGENTS.md first.
2. Prefer the smallest change that advances the current milestone.
3. Update documentation (especially event schemas and architecture) in the same PR/commit when contracts change.
4. After significant work, summarize decisions and any deviations.

---

## 8. Definition of Done (for any feature)

- Code compiles and tests pass
- Works with `docker compose up`
- Events are properly keyed by `storyId`
- Correlation IDs flow through the system
- Logging is useful for debugging the flow
- Documentation reflects the change

---

**This file is living documentation.**  
When in doubt, prefer the rules above over inventing new patterns.
