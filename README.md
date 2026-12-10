# MarketInsightsCMP

Assessment starter for a Lead Compose Multiplatform Developer role. Includes a multi-module KMP/CMP architecture, a mock high-frequency market stream, analyst research cards, shared trade validation, SwiftUI interoperability sample, ADR and mentoring-oriented PR review.

## Targets
- Android: Compose Multiplatform screen hosted by an Android Activity.
- iOS: CMP screen hosted by `iosApp/`; alternative native SwiftUI trade ticket calls the shared `TradeValidator`.
- JVM: included as a module target for fast common-code verification.

## Build
Requires JDK 17+, Android SDK, and a compatible Xcode installation for iOS framework builds.

```bash
gradle tasks
gradle allTests
gradle :composeApp:assembleDebug
```

For a conventional wrapper in your own clone, run `gradle wrapper --gradle-version 8.14.3` once and commit the generated wrapper files.

Open `iosApp/` in Xcode after generating/syncing the iOS framework from the Gradle project. The repository contains Swift source integration points and an SPM binary-target manifest template; Xcode project/workspace generation, XCFramework creation and signing are environment-specific and must be completed on macOS.

## Important demo limitations
- Market values are synthetic and must never be used for investment decisions.
- This is a foundational assessment implementation, not an exchange-connected trading system.
- The 20 Hz mock feed illustrates continuous updates. A production feed needs protocol-specific reconnect, sequencing, gap detection, entitlement, timestamp, backpressure and observability policies.
- Client validation is advisory. Backend risk and order acceptance are authoritative.
- Swift/Kotlin generated symbol names can vary by compiler/export settings; verify the generated `Shared` framework interface in Xcode.

## Assessment documents
- `docs/ADR.md` — architecture decision record and stakeholder trade-offs.
- `docs/CODE_REVIEW.md` — coaching-focused PR review and corrected pattern.
- `docs/ARCHITECTURE.md` — Mermaid diagrams.
- `docs/GIT_WORKFLOW.md` — suggested Git practices.
