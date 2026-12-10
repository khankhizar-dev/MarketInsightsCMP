# ADR-001 — Market Insights & Execution architecture

**Status:** Proposed for assessment  
**Decision owners:** Mobile Platform Lead, Trading Product, UX, Backend Architecture  
**Targets:** Android and iOS  
**Date:** 10 December 2026

## Context and decision

The feature combines rapidly changing equity/bond quotes, analyst research and a trade
ticket. The UI must stay responsive while execution semantics remain lossless and auditable.
We choose **Clean Architecture + feature-oriented Gradle modules + MVI-style immutable UI
state**, with **Compose Multiplatform** for the shared market/research experience and
**Kotlin Multiplatform domain rules** consumed by both CMP and native SwiftUI.

The composition root owns concrete dependency wiring. Feature modules depend on domain
contracts; data adapters implement those contracts. This keeps transport and vendor details
out of presentation and makes mock-to-production replacement testable.

## State and market-data policy

The mock feed emits a snapshot every 50 ms. Production should ingest the full feed on a
background dispatcher, validate sequence numbers and timestamps, detect gaps, and aggregate
the latest quote per instrument. The UI receives bounded snapshots at a measured render
cadence. `conflate`/`sample` may be used **only** on the replaceable display stream. A screen
needs the newest quote, not every intermediate visual state.

The UI uses immutable state snapshots, stable LazyColumn keys, a bounded 48-sample history,
and Canvas for the sparkline. This limits object growth and avoids a large composable tree.
Loading/error/stale-feed states should be explicit in production. Trade-ticket input state
is separate from quote state so a burst of ticks cannot overwrite user input.

**Non-negotiable:** order commands, acknowledgements, fills, cancels, risk decisions and audit
events are not display snapshots. They must use durable, ordered, acknowledged processing;
never apply lossy Flow operators to them.

## State ownership and cancellation

Screen-bound work is started by a composition-owned `LaunchedEffect`; leaving the screen
cancels collection. A production shared feed service may have an application/session scope,
but ownership and shutdown must be explicit. Prefer read-only `StateFlow` to expose long-lived
state from a shared ViewModel/presenter, and collect with lifecycle awareness on each platform.
Never use `GlobalScope`.

## Kotlin/Native memory management

Current Kotlin/Native uses a tracing garbage collector and its modern memory model supports
sharing mutable object graphs; the legacy freezing model is not a blanket requirement.
ARC and Kotlin GC have different lifetimes. Keep Swift callbacks/objects from being retained
indefinitely by Kotlin, cancel jobs, dispose subscriptions, break retain cycles, and profile
allocation/GC behavior on real iOS devices. Do not assume a specific pause duration without
measurement. Keep Swift-facing APIs small; the `TradeValidatorBridge` exposes primitive
inputs and a nullable string rather than requiring Swift to inspect Kotlin sealed classes.

## Trade execution boundary

Shared `TradeValidator` performs immediate client-side UX checks only. It is not an
authorization or risk engine. The backend remains authoritative for account entitlements,
buying power, suitability, market state, price bands, trading limits and final acceptance.
Submit orders with a unique idempotency key; model pending, accepted, rejected, partially
filled, filled and cancelled states from authoritative server events. A successful transport
response is not proof of execution.

## Stakeholder impact

- **Product:** common UI and domain rules reduce duplicated delivery effort and platform
  divergence; bounded display work protects responsiveness during market bursts.
- **UX:** shared components improve parity; native escape hatches remain available for
  platform conventions and accessibility.
- **Backend:** clear contracts separate replaceable quote snapshots from durable order
  commands; sequence, stale-data and acknowledgement semantics can be agreed explicitly.
- **Engineering:** feature modules allow parallel ownership and testing; the trade-off is
  Gradle complexity and the need for API/version governance.

## Alternatives considered

| Option | Trade-off | Decision |
|---|---|---|
| Native SwiftUI + native Compose, shared KMP domain | Maximum native control, duplicated UI work | Keep as supported path for platform-specific screens |
| Fully shared CMP UI | Fast parity, fewer duplicated components, some native UX constraints | Chosen for market/research screen |
| MVVM | Familiar and valid for many screens | Acceptable; MVI-style state chosen for explicit transitions and burst-driven state reasoning |

## Acceptance criteria

Android and iOS compile; market/research screen renders; trade validation is covered by
common tests; the iOS bridge is verified against generated framework headers; profiling
demonstrates target frame-time behavior on representative devices; backend execution
semantics are documented before real order submission.
