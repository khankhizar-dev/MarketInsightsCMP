# Git workflow

The repository history is organized around focused changes: project setup, iOS integration,
architecture documentation, CI setup and dependency/build corrections.

For continued work, use short-lived branches and conventional commits:

```bash
git switch -c feat/market-chart
# implement and test one cohesive change
git add feature/market
git commit -m "feat(market): add bounded price sparkline"
git push -u origin feat/market-chart
```

Recommended branch policy:
- `main` stays releasable.
- Feature branches are short-lived and reviewed through pull requests.
- Rebase local work on the latest `main`; do not rewrite shared branches.
- Squash or retain focused commits according to team policy.
- Require CI and at least one review before merge.
- Never commit signing keys, API secrets, market-data credentials or user data.

Suggested commit scopes: `build`, `core`, `domain`, `data`, `market`, `research`,
`execution`, `ios`, `docs`, `ci`.
