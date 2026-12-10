package com.example.market.feature.market

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.market.domain.repository.ResearchRepository
import com.example.market.domain.model.MarketTick
import com.example.market.domain.model.ResearchCall
import com.example.market.domain.usecase.ObserveMarketUseCase
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.conflate

@Stable
data class MarketUiState(val ticks: List<MarketTick> = emptyList(), val research: List<ResearchCall> = emptyList(), val loading: Boolean = true, val error: String? = null)

/** Minimal screen-scoped state holder for the assessment demo. In production inject dependencies via DI. */
class MarketPresenter(
    private val observeMarket: ObserveMarketUseCase,
    private val researchRepository: ResearchRepository
) {
    var state by mutableStateOf(MarketUiState())
        private set

    suspend fun start() {
        state = state.copy(research = researchRepository.getResearchCalls(), loading = false)
        observeMarket().conflate().collectLatest { latest -> state = state.copy(ticks = latest) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketScreen(presenter: MarketPresenter) {
    val state = presenter.state
    LaunchedEffect(presenter) { presenter.start() }
    Scaffold(topBar = { TopAppBar(title = { Text("Market Insights & Execution") }) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Text("LIVE MARKETS", style = MaterialTheme.typography.labelLarge) }
            items(state.ticks, key = { it.symbol }) { tick -> MarketTickCard(tick) }
            item { Spacer(Modifier.height(8.dp)); Text("ANALYST RESEARCH", style = MaterialTheme.typography.labelLarge) }
            items(state.research, key = { it.id }) { call -> ResearchCard(call) }
        }
    }
}

@Composable private fun MarketTickCard(tick: MarketTick) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) { Text(tick.symbol, style = MaterialTheme.typography.titleMedium); Text(tick.displayName, style = MaterialTheme.typography.bodySmall) }
            Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                Text(formatPrice(tick.price, if (tick.type.name == "BOND") 3 else 2) + if (tick.type.name == "BOND") "%" else "")
                Text(formatPrice(tick.changePercent, 2) + "%", color = if (tick.changePercent >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable private fun ResearchCard(call: ResearchCall) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(call.symbol, style = MaterialTheme.typography.labelLarge); Text(call.recommendation, style = MaterialTheme.typography.labelMedium) }
            Text(call.title, style = MaterialTheme.typography.titleSmall)
            Text("${call.analyst} · ${call.publishedAt}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun formatPrice(value: Double, decimals: Int): String {
    val factor = if (decimals == 3) 1000.0 else 100.0
    val rounded = kotlin.math.round(kotlin.math.abs(value) * factor).toLong()
    val whole = rounded / factor.toLong()
    val fraction = (rounded % factor.toLong()).toString().padStart(decimals, '0')
    val sign = if (value < 0) "-" else ""
    return "$sign$whole.$fraction"
}
