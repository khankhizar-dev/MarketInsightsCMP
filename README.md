# MarketInsightsCMP — Market Insights & Execution

A Kotlin Multiplatform / Compose Multiplatform assessment project for a capital-markets
trading experience. It demonstrates a shared market/research UI, shared trade validation,
a SwiftUI host/interop example, and architecture documentation.

> **Assessment/demo boundary:** market data and analyst research are deterministic-shape mock
> data, not licensed market data. The trade ticket performs client-side validation only. It
> does not connect to an order-management system and must not be used to submit real orders.

## Feature walkthrough

- Live equity (`ACME`) and bond-yield (`US10Y`) snapshots emitted by a cold Kotlin `Flow`
  at 20 Hz.
- A bounded 48-point per-instrument sparkline rendered with Compose `Canvas`.
- Static analyst research calls with stable LazyColumn keys.
- A sample buy-side ticket that invokes shared `TradeValidator` logic.
- CMP shared UI hosted by Android and iOS.
- A native SwiftUI trade-entry example consuming a primitive-only Kotlin bridge.

## Architecture

```text
composeApp (composition root / CMP host)
   ├── feature:market ───────┐
   ├── data (mock adapters)  │
   └── domain ──────────────┤
                            ▼
                  domain contracts / models
                     ▲               ▲
                     │               │
                  data adapters   feature UI
```

`feature:market` depends on domain abstractions, never on concrete data implementations.
The composition root wires `MockMarketRepository` and `MockResearchRepository`. Replace
those adapters with Ktor-backed implementations and injected dependencies in production.

## Modules

| Module | Responsibility |
|---|---|
| `composeApp` | Android app, iOS framework, shared composition root |
| `core:common` | Shared core primitives |
| `core:network` | Ktor networking foundation |
| `core:designsystem` | Shared Compose design-system dependencies |
| `domain` | Models, repository contracts, use cases, trade validation |
| `data` | Mock market and research repository implementations |
| `feature:market` | Market/research screen and screen state |
| `feature:research` | Research feature boundary |
| `feature:execution` | Trade execution feature boundary and tests |
| `iosApp` | SwiftUI app host and native interoperability example |

## Toolchain

- JDK 17
- Gradle Wrapper 8.13
- Android Gradle Plugin 8.11.2
- Kotlin 2.2.20
- Compose Multiplatform 1.9.3
- Android SDK platform 36
- Xcode on macOS for iOS targets

Gradle 9.x is intentionally not used: this AGP 8.11.2 build is configured for the Gradle 8.x
line. `android.useAndroidX=true` is enabled in `gradle.properties`.

## Build and test

From the repository root:

```bash
./gradlew --version
./gradlew clean
./gradlew :composeApp:compileDebugKotlinAndroid
./gradlew :data:allTests :feature:execution:allTests
./gradlew build
```

On macOS with Xcode installed, verify the iOS simulator framework:

```bash
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64
```

To build a device framework, use:

```bash
./gradlew :composeApp:linkDebugFrameworkIosArm64
```

The exact Xcode run configuration and signing team are machine-specific. The repository
includes the Swift source host; generate/open an Xcode project on macOS and link the generated
`Shared` framework before running the SwiftUI app.

## iOS integration options

**Primary path — CMP UI:** `iosApp/ContentView.swift` hosts `MainViewController()` from
the generated `Shared` framework. The shared screen is rendered by Compose Multiplatform.

**Interop path — native SwiftUI:** `iosApp/NativeInterop/TradeEntryView.swift` calls
`TradeValidatorBridge`, a Kotlin API designed to expose primitive Swift-friendly types.
This illustrates sharing business rules while keeping a native SwiftUI surface.

`iosApp/Package.swift.template` is an SPM binary-target template. It becomes usable after
building `Shared.xcframework`, copying it into `iosApp/Frameworks/`, and renaming the
template to `Package.swift`. The generated framework is not checked in.

## Performance design

- The mock producer emits snapshots every 50 ms (20 Hz), not one event per individual
  instrument.
- `conflate()` is applied at the presentation boundary because intermediate display
  snapshots may be skipped; the latest snapshot is what the screen needs.
- A bounded history prevents unbounded memory growth.
- Stable item keys prevent list identity churn.
- The chart uses Canvas rather than creating a composable for every data point.
- Production feed decoding, validation and aggregation should run off the main thread.
- Execution commands, order acknowledgements, fills, risk events and audit records must
  never use a lossy display operator such as `conflate()`.

## Assessment documents

- [ADR / stakeholder tech spec](docs/ADR.md)
- [Architecture and data-flow diagrams](docs/ARCHITECTURE.md)
- [Mentoring PR review](docs/CODE_REVIEW.md)
- [Git workflow](docs/GIT_WORKFLOW.md)
- [Gradle compatibility notes](GRADLE_COMPATIBILITY.md)

## Known limitations / next production steps

1. Replace mock repositories with authenticated Ktor/WebSocket adapters and explicit
   reconnect, sequence-gap, stale-feed and market-session policies.
2. Add DI (for example Koin) at the composition root; the assessment keeps construction
   explicit to make module boundaries visible.
3. Add lifecycle-aware shared state collection and a platform-specific lifecycle owner
   for long-lived feed services.
4. Add benchmark and profiler evidence on representative Android and iOS devices.
5. Connect the trade ticket to a backend order API with idempotency keys, authorization,
   risk checks, acknowledgements and order-state reconciliation.
6. Validate the Swift generated API in Xcode; Kotlin/Native naming can vary by compiler
   version and framework export settings.

## GitHub submission

Create a public repository, then:

```bash
git remote add origin https://github.com/<your-user>/MarketInsightsCMP.git
git push -u origin main
```

Do not claim CI/build success until the workflow has run successfully on GitHub Actions.
