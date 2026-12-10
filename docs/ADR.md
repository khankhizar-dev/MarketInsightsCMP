# ADR-001: Market Insights & Execution multiplatform architecture

- **Status:** Proposed
- **Decision owners:** Mobile Platform / Trading Product / Backend
- **Date:** 2026-12-10

## Context
The module presents rapidly changing equities and bond yields, analyst research and a trade ticket across Android and iOS. The UI must remain responsive without allowing presentation optimizations to alter order semantics. Market ticks are replaceable snapshots for display; submitted orders are durable business commands.

## Decision
Adopt Clean Architecture with feature-oriented Gradle modules. Keep domain models, validation and repository contracts in Kotlin Multiplatform. Use Compose Multiplatform for the shared market/research experience, with explicit native escape hatches. Use unidirectional MVI-style state at the UI boundary: immutable `MarketUiState`, user intents, and one-way state updates. Data implementations own transport, parsing, reconnect policy and caching.

## High-frequency feed and UI performance
The demo emits a 20 Hz mock snapshot. Production ingestion should separate transport frequency from render frequency: decode and validate off the main thread, retain the latest value per instrument, and publish bounded/coalesced snapshots to UI. Use `conflate` or `sample` only on the display stream where intermediate visual states are intentionally discardable. Never conflate execution commands, acknowledgements, fills, risk events or audit events. Use stable LazyColumn keys, immutable snapshots, narrow state reads and avoid allocating expensive derived objects on every tick. Profile frame time, allocations and recomposition before selecting a target render cadence.

## State, lifecycle and concurrency
Expose read-only `StateFlow` from production presenters/ViewModels and collect lifecycle-aware on each platform. Scope work to screen/application lifecycle; cancel feed collection when the screen is no longer active unless a shared feed service owns it. Represent loading, stale, disconnected and error states explicitly. Preserve user-entered trade-ticket state separately from rapidly changing quote state.

## Kotlin/Native memory considerations
Modern Kotlin/Native uses a tracing garbage collector and supports sharing mutable object graphs under its current memory model; the legacy freezing model should not be applied as a blanket rule. Avoid retaining Swift objects or callbacks longer than needed, break callback cycles, cancel long-lived jobs, and test allocation/latency on real iOS devices. Treat GC pauses and ARC/Kotlin object lifetime interactions as profiling concerns, not assumptions. Keep Swift-facing APIs small and stable.

## Trade execution boundary
Client-side `TradeValidator` provides immediate UX feedback only. Backend remains authoritative for entitlements, buying power, suitability, market status, price bands, risk, idempotency and final acceptance. Order submission must use an idempotency key and model pending/accepted/rejected/partially-filled/filled/cancelled states. Never infer execution from a successful HTTP transport alone; consume the authoritative order acknowledgement/event.

## Consequences and business value
- Shared domain rules reduce Android/iOS drift and shorten delivery of common workflows.
- Shared CMP market/research UI increases consistency and reduces duplicate implementation effort.
- Native interop retains access to platform capabilities and enables gradual adoption by iOS specialists.
- Bounded display updates protect perceived responsiveness during market bursts.
- Explicit execution semantics protect correctness and auditability.
- Feature modules allow parallel team ownership and faster builds, at the cost of Gradle configuration and API governance.

## Alternatives considered
1. **Fully native UI + shared KMP domain:** strongest native flexibility, but duplicates most presentation work. Retain as a supported integration pattern for screens requiring highly platform-specific UX.
2. **All-shared CMP UI:** fastest UI parity, but may constrain platform-specific interaction. Chosen for this assessment's market/research screen with native escape hatches.
3. **MVVM:** viable for simpler screens. MVI-style immutable state is preferred here because explicit state transitions are easier to reason about under rapid asynchronous updates.
