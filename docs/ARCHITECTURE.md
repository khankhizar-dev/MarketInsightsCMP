# Architecture overview

```mermaid
flowchart TB
  UI[Compose Multiplatform UI] --> PRES[Market Presenter / MVI State]
  PRES --> UC[Domain Use Cases]
  UC --> REPO[Repository Contracts]
  REPO -. implemented by .-> DATA[Data module]
  DATA --> MOCK[Mock market + research sources]
  DATA --> NET[Ktor / production market transport]
  SWIFT[Native SwiftUI host / interop] --> SHARED[Generated Shared framework]
  SHARED --> UC
```

```mermaid
sequenceDiagram
  participant Feed as Market Feed
  participant Repo as MarketRepository
  participant Presenter as Market Presenter
  participant UI as Compose UI
  Feed->>Repo: Tick stream
  Repo->>Presenter: latest snapshot Flow
  Presenter->>UI: immutable UI state
  Note over Repo,UI: Display stream may coalesce; execution events must not.
```
