# Architecture and data flow

## Module dependency rule

```mermaid
flowchart TD
  App[composeApp / composition root] --> Market[feature:market]
  App --> Data[data adapters]
  App --> Domain[domain]
  Market --> Domain
  Data --> Domain
  Domain --> Core[core:common]
```

Presentation depends on domain abstractions. Data depends on domain contracts and implements
them. The composition root is the only place that knows both concrete data classes and
feature construction.

## Market display flow

```mermaid
sequenceDiagram
  participant Source as MarketDataSource
  participant Repo as MarketRepository
  participant Presenter as MarketPresenter
  participant UI as Compose UI
  Source->>Repo: quote events / snapshots
  Repo->>Presenter: Flow<List<MarketTick>>
  Note over Presenter: conflate display snapshots<br/>retain bounded history
  Presenter->>UI: immutable state snapshot
  UI->>UI: LazyColumn stable keys + Canvas sparkline
```

The demo's `MockMarketRepository` is a cold Flow. Production transport should be a WebSocket
source with authentication, reconnect/backoff, heartbeat, sequence-gap detection, schema
validation, clock-skew policy and stale-data indication. The repository maps transport DTOs
to domain models; it does not expose socket types to UI.

## Trade command flow

```mermaid
sequenceDiagram
  participant UI as Trade UI
  participant Validator as Shared TradeValidator
  participant API as Order API
  participant OMS as Order Management System
  UI->>Validator: validate local inputs
  Validator-->>UI: immediate UX result
  UI->>API: submit(order, idempotencyKey)
  API->>OMS: authorized order command
  OMS-->>API: accepted / rejected acknowledgement
  API-->>UI: authoritative order state
```

The assessment includes only the local validation step. The remaining backend flow is a
target architecture, not an implemented or connected service.

## Performance and state rules

1. Do expensive parsing/aggregation off the UI thread.
2. Keep only the latest display snapshot per instrument at the presentation boundary.
3. Use `conflate` only when intermediate visual states are disposable.
4. Keep a fixed-size history buffer; never retain every tick in UI state.
5. Keep quote state independent from trade form state.
6. Use stable keys and Canvas for dense time-series rendering.
7. Measure recomposition, allocations, dropped frames and p95/p99 frame duration.
8. Never conflate orders, fills, acknowledgements or audit events.

## Suggested production performance gates

These are proposed targets to validate on agreed reference devices, not measured results:
- UI frame budget: 16.7 ms for 60 Hz devices; 8.3 ms for 120 Hz devices.
- No unbounded queues or history collections.
- Feed ingestion and decoding do not block the main thread.
- Instrument count, update frequency and burst profile are agreed with backend before
  setting sampling cadence.
- Track stale-feed duration and sequence gaps as product-visible health signals.
