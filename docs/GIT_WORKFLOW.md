# Suggested Git workflow

Use trunk-based development with short-lived branches:

1. `main` always builds and passes CI.
2. Branch names: `feat/market-feed`, `feat/ios-interop`, `docs/assessment-adr`.
3. Commit by coherent change: `build: add KMP module graph`, `feat(market): add mock tick stream`, `feat(ui): render market and research`, `feat(ios): add SwiftUI interop sample`, `docs: add ADR and PR review`.
4. Open PRs with context, design, tests, screenshots and risk notes. Require at least one review for architecture-sensitive modules.
5. Rebase small feature branches; resolve conflicts by module ownership and rerun affected tests. Avoid force-pushing shared branches.
6. Tag the submitted revision, e.g. `assessment-v1.0.0`.
