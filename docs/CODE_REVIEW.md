# PR review — research calls fetching

**Review verdict: Request changes.** The snippet is understandable as a first attempt, but it
has lifecycle, concurrency, state-observation and error-handling problems. The goal is to
help the engineer understand the declarative and multiplatform model, not just replace code.

## Inline review comments

**1. `GlobalScope.launch` — lifecycle leak / unstructured concurrency**

`GlobalScope` has no relationship to a screen, ViewModel or application session. The request
can outlive the UI, cannot be cancelled by its owner, and makes deterministic tests harder.
On Android use `viewModelScope`; in shared KMP presentation inject an owned scope or expose a
cold Flow and collect it from a lifecycle-aware owner. Never use `GlobalScope` as a shortcut.

**2. `mutableListOf<String>()` — not observable UI state**

Compose does not observe an ordinary mutable collection. Mutating it does not necessarily
trigger recomposition, and exposing it lets arbitrary callers mutate state. Publish immutable
snapshots through `StateFlow<ResearchUiState>` (or Compose `State` for a strictly
composition-scoped sample).

**3. `researchCalls = result` — property reassignment is not a state transition**

The property is neither a `StateFlow` nor Compose state. The declarative contract is:
update private state, publish a new immutable snapshot, and let the UI render that snapshot.

**4. API call directly in ViewModel — missing repository boundary**

Move API access, DTO mapping, caching and error translation into `ResearchRepository`.
Keep the presentation layer dependent on the repository contract, not Ktor/Retrofit types.

**5. No loading/error/cancellation model**

A suspend call can fail. Model loading, success and failure explicitly. Rethrow
`CancellationException`; swallowing cancellation breaks structured concurrency. Avoid
catching `Throwable`, which also catches fatal VM errors.

## Suggested Android implementation

```kotlin
data class ResearchUiState(
    val isLoading: Boolean = false,
    val calls: List<String> = emptyList(),
    val error: String? = null,
)

class ResearchViewModel(
    private val repository: ResearchRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(ResearchUiState())
    val state: StateFlow<ResearchUiState> = _state.asStateFlow()

    fun refresh() = viewModelScope.launch {
        _state.update { it.copy(isLoading = true, error = null) }
        try {
            val calls = repository.getCalls()
            _state.update { it.copy(isLoading = false, calls = calls) }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            _state.update {
                it.copy(
                    isLoading = false,
                    error = error.message ?: "Unable to load research"
                )
            }
        }
    }
}
```

`ResearchRepository` above is an interface returning domain models. In common KMP code,
do not assume Android's `ViewModel` or `viewModelScope` is available unless a multiplatform
lifecycle implementation is deliberately adopted. A plain Kotlin presenter can receive a
`CoroutineScope` from its owner and expose `StateFlow`; the owner cancels that scope.

## Reactive Flow guidance

- `Flow` is a stream contract; a repository can expose `Flow<List<ResearchCall>>` if research
  updates are live, or a `suspend` function for one-shot fetches.
- `StateFlow` is appropriate for current UI state and always has a latest value.
- `SharedFlow` is appropriate for broadcast events that are not state snapshots.
- Use `flatMapLatest` for search/filter requests where a newer query cancels stale work.
- Use `combine` to derive screen state from independent quote/research streams.
- Apply `catch` at a deliberate boundary and preserve cancellation semantics.
- Use `stateIn` with a lifecycle-owned scope when a cold stream must become shared state.

## Mentoring note

The main learning is ownership: every coroutine has a lifecycle owner, every UI mutation
publishes observable state, and every platform consumes the same domain contract without
importing platform-only lifecycle APIs into common code. This makes behavior predictable,
testable and safe across Android and iOS.
