# PR Review: Research calls fetching

**Verdict: Request changes** — the intent is clear, but this implementation has lifecycle, concurrency, state-observation and error-handling defects.

### 1. Avoid `GlobalScope`
`GlobalScope` detaches the coroutine from a screen or application lifecycle. The request can outlive the screen, cannot be cancelled by its owner, and makes tests harder. Inject a lifecycle-owned scope (Android ViewModel scope, or a shared presenter scope explicitly cancelled on dispose) or expose a cold `Flow` from the repository and collect it from a lifecycle-aware UI owner.

### 2. Do not mutate an ordinary list as UI state
`mutableListOf` is not observable by Compose. Reassigning a property does not automatically trigger recomposition, and callers can mutate the collection without a state transition. Publish immutable snapshots through `StateFlow<ResearchUiState>`; keep the mutable flow private and expose `asStateFlow()`.

### 3. Keep networking behind a repository
The ViewModel should not know transport details. `ResearchRepository` owns API access, mapping, caching and error translation. A use case can be added where it provides meaningful business orchestration; avoid creating pass-through abstractions without value.

### 4. Model loading, success and failure
A suspend call can throw. Catch expected exceptions at the boundary and expose an explicit UI state. Do not swallow `CancellationException`; rethrow it so structured cancellation works.

### Suggested implementation (Android ViewModel example)

```kotlin
data class ResearchUiState(
    val isLoading: Boolean = false,
    val calls: List<ResearchCall> = emptyList(),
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
            _state.update { it.copy(isLoading = false, error = error.message ?: "Unable to load research") }
        }
    }
}
```

For shared KMP presentation, do not assume Android's `ViewModel` exists in `commonMain`. Either use a multiplatform lifecycle/ViewModel solution consistently or create a plain Kotlin presenter whose scope is injected and explicitly cancelled by its owner. SwiftUI can consume the shared state through a supported Flow-to-AsyncSequence bridge or a small Swift adapter.

### Coaching note
The key shift from imperative Android UI to declarative UI is: mutate internal state, publish a new immutable state snapshot, and let the UI render that snapshot. The owner of asynchronous work must also own cancellation.
