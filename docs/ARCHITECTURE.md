# Architecture Overview – NarrativeForge

## 1. High-Level System Context

```mermaid
flowchart TB
    User[User / Frontend]
    API[Story Service<br/>REST + WebSocket]
    Kafka[(Apache Kafka)]
    Agents[AI Agents<br/>Plot / Character / Consistency / Narrator]
    DB[(PostgreSQL + pgvector)]
    Ollama[Ollama<br/>Local LLMs]

    User -->|HTTP / WS| API
    API -->|produce story.events| Kafka
    Kafka -->|consume| Agents
    Agents -->|Spring AI| Ollama
    Agents -->|produce agent.responses / story.updates| Kafka
    API -->|persist + read| DB
    Agents -->|RAG / memory| DB
    Kafka -->|story.updates| API
    API -->|push updates| User
```

## 2. Event Flow (Happy Path)

```mermaid
sequenceDiagram
    participant U as User
    participant API as Story API
    participant K as Kafka
    participant PA as PlotAgent
    participant CA as CharacterAgent
    participant Cons as ConsistencyAgent
    participant NA as NarratorAgent
    participant N as Notification

    U->>API: POST /stories/{id}/events
    API->>K: story.events (key=storyId)
    K->>PA: AgentRequest
    K->>CA: AgentRequest
    K->>Cons: AgentRequest (with RAG)
    PA->>K: AgentResponse
    CA->>K: AgentResponse
    Cons->>K: AgentResponse + memory
    K->>NA: Aggregated context
    NA->>K: story.updates
    K->>N: story.updates
    N->>U: WebSocket / SSE push
```

## 3. Modular Monolith Package View

```
com.narrativeforge
├── shared
│   ├── events          # All event records / DTOs
│   ├── messaging       # Kafka producers, common headers, correlation
│   └── domain          # Shared value objects
├── story
│   ├── api             # REST controllers
│   ├── domain          # Story aggregate, repositories
│   └── application     # Use cases / services
├── agent
│   ├── plot
│   ├── character
│   ├── consistency     # Includes RAG logic
│   ├── narrator
│   └── critic          # Optional
├── notification        # WebSocket / SSE handlers
└── config              # Kafka topics, Spring AI, etc.
```

## 4. Kafka Topics & Consumer Groups

| Topic              | Producers              | Consumer Groups                          | Key       |
|--------------------|------------------------|------------------------------------------|-----------|
| story.events       | Story API             | agent-dispatcher / individual agents     | storyId  |
| agent.requests     | Dispatcher / API      | plot-agent-group, character-agent-group... | storyId |
| agent.responses    | All Agents            | story-aggregator-group                   | storyId  |
| story.updates      | Aggregator / Narrator | notification-group                       | storyId  |
| story.dlq          | Any consumer on failure | (ops / manual review)                  | storyId  |

## 5. Key Design Patterns Used

- **Event-Driven Choreography** (primary) – agents react to events rather than being centrally orchestrated.
- **Modular Monolith** – clear boundaries, single deployment unit.
- **Outbox-style thinking** (optional later) – for strong consistency between DB and Kafka if needed.
- **RAG for Memory** – ConsistencyAgent retrieves relevant past chunks via pgvector.
- **Correlation / Causation IDs** – full distributed tracing of a story evolution.
- **Idempotent Consumers** – safe reprocessing.
- **Dead Letter Queue** – isolation of poison messages.

## 6. Deployment View (Local)

```
docker-compose.yml
├── kafka (KRaft)
├── postgres (with pgvector)
├── ollama
└── (optional) redis
```

Spring Boot application connects to all of the above.

---

This architecture prioritizes **learnability**, **demoability**, and **correct event-driven thinking** over maximum scale.
